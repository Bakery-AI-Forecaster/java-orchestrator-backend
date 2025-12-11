package com.bakery.forecaster.service;

import com.bakery.forecaster.client.MlServiceClient;
import com.bakery.forecaster.dto.DailyWeatherForecastDto;
import com.bakery.forecaster.dto.ml.*;
import com.bakery.forecaster.mapper.PredictionMapper;
import com.bakery.forecaster.mapper.SaleMapper;
import com.bakery.forecaster.model.*;
import com.bakery.forecaster.model.enm.PlanStatus;
import com.bakery.forecaster.repository.FactSaleRepository;
import com.bakery.forecaster.repository.ForecastPlanRepository;
import com.bakery.forecaster.repository.ProductRepository;
import com.bakery.forecaster.repository.RecipeRepository;
import com.bakery.forecaster.service.mockpos.PosSaleDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrchestratorService {

    private final SalesHistoryService salesHistoryService;
    private final FactSaleRepository factSaleRepository;
    private final MlServiceClient mlServiceClient;
    private final WeatherService weatherService;

    private final ProductRepository productRepository;
    private final RecipeRepository recipeRepository;
    private final ForecastPlanRepository forecastPlanRepository;

    private final SaleMapper saleMapper;
    private final PredictionMapper predictionMapper;

    @Value("${integration.callback-base-url}")
    private String callbackBaseUrl;

    // Храним последнюю запущенную дату. volatile гарантирует видимость между потоками.
    private volatile LocalDate lastForecastDate;

    /**
     * Фаза 1: Инициирует ночной процесс.
     * Загружает продажи и отправляет их на дообучение.
     */
    @Async
    public void startNightlyProcess(LocalDate date) {
        log.info("=== ЗАПУСК НОЧНОГО ПРОЦЕССА для даты {} ===", date);
        this.lastForecastDate = date; // СОХРАНЯЕМ ДАТУ

        try {
            // Шаг 1: Загрузить и сохранить продажи за вчерашний день
            LocalDate salesDate = date.minusDays(1);
            List<PosSaleDto> salesFromPos = salesHistoryService.fetchAndSaveSales(salesDate);

            if (salesFromPos.isEmpty()) {
                log.warn("Нет данных о продажах для отправки на обучение. Процесс остановлен.");
                return;
            }

            // Шаг 2: Получить свежесохраненные данные из БД
            List<MlSaleDataDto> dataForMl = saleMapper.toMlSaleDataDtoList(salesFromPos);

            // Шаг 3: СОБРАТЬ ПОЛНЫЙ ЗАПРОС
            String callbackUrl = callbackBaseUrl + "/api/integration/model-callback";
            MlRetrainRequestDto retrainRequest = new MlRetrainRequestDto(callbackUrl, dataForMl);

            // Шаг 4: Отправить ГОТОВЫЙ запрос на дообучение
            mlServiceClient.startRetraining(retrainRequest)
                    .thenAccept(voidResult -> {
                        // Эта часть выполнится, ТОЛЬКО ЕСЛИ не было ошибок
                        log.info("--- Фаза 1 (Инициация) успешно завершена. Ожидаем callback от ML-сервиса. ---");
                    })
                    .exceptionally(error -> {
                        // Эта часть выполнится, ТОЛЬКО ЕСЛИ была ошибка
                        log.error("!!! ЗАВЕРШЕНИЕ ПРОЦЕССА ИЗ-ЗА ОШИБКИ в Фазе 1: {}", error.getMessage());
                        // Здесь можно отправить алерт
                        return null; // Обязательно вернуть что-то в exceptionally
                    });

        } catch (Exception e) {
            log.error("!!! КРИТИЧЕСКАЯ ОШИБКА в Фазе 1 ночного процесса!", e);
            // Здесь в реальной системе могла бы быть отправка алерта в Sentry/Grafana/Telegram
        }
    }

    /**
     * Фаза 2: Обрабатывает результат дообучения.
     * Запускает процесс получения прогноза и сохранения плана.
     * ВАЖНО: Этот метод должен выполняться в новой транзакции.
     */
    @Transactional
    public void handleTrainingCompletion(MlCallbackPayloadDto payload) {
        log.info("=== ЗАПУСК Фазы 2 (Завершение) после callback ===");

        if (!"SUCCESS".equalsIgnoreCase(payload.getStatus())) {
            log.error("!!! Обучение модели завершилось с ОШИБКОЙ. Сообщение: '{}'. Прогноз на сегодня не будет создан.", payload.getMessage());
            return;
        }

        if (lastForecastDate == null) {
            log.error("!!! Не найдена дата для прогноза. Процесс прерван.");
            return;
        }
        LocalDate forecastDate = this.lastForecastDate; // ИСПОЛЬЗУЕМ СОХРАНЕННУЮ ДАТУ

        log.info("Обучение модели завершилось успешно. Метрика MAE: {}", payload.getMetrics().getMae());
//        LocalDate forecastDate = LocalDate.now(); // Прогноз всегда на сегодня (так как процесс ночной)

        // Шаг 1: Получаем прогноз погоды
        DailyWeatherForecastDto weatherForecast = weatherService.getForecastForTomorrow();
        log.info("Получен прогноз погоды на {}: {}°C, {}", forecastDate, weatherForecast.getAverageTemperature(), weatherForecast.getPredominantWeather());

        // Шаг 2: Получаем все товары
        List<Product> allProducts = productRepository.findAll();
        if (allProducts.isEmpty()) {
            log.warn("В БД нет ни одного товара. Процесс прогнозирования остановлен.");
            return;
        }

        // Шаг 3: Готовим запрос для ML-сервиса
        List<MlPredictRequestItemDto> requestItems = predictionMapper.toPredictRequestDtoList(allProducts, weatherForecast, forecastDate);

        // Шаг 4: Получаем прогноз
        List<MlPredictResponseItemDto> predictions = mlServiceClient.getPrediction(requestItems);
        if (predictions.isEmpty()) {
            log.error("!!! ML-сервис вернул пустой прогноз. План не будет создан.");
            return;
        }
        log.info("Получено {} прогнозов от ML-сервиса.", predictions.size());

        // Шаг 5: Сохраняем план
        saveForecastPlan(forecastDate, predictions, allProducts);

        log.info("--- Ночной процесс полностью завершен. План на {} успешно сформирован и сохранен в БД. ---", forecastDate);
    }

    private void saveForecastPlan(LocalDate forecastDate, List<MlPredictResponseItemDto> predictions, List<Product> allProducts) {
        // НОВАЯ ЛОГИКА: ПРОВЕРКА И УДАЛЕНИЕ СТАРОГО ПЛАНА
        forecastPlanRepository.findByDate(forecastDate).ifPresent(existingPlan -> {
            log.warn("Найден существующий план (ID: {}) на дату {}. Он будет удален и заменен новым.", existingPlan.getId(), forecastDate);
            forecastPlanRepository.delete(existingPlan);
            forecastPlanRepository.flush(); // Принудительно отправляем команду DELETE в БД
        });

        // Создаем карту для быстрого доступа к продуктам по SKU
        Map<String, Product> productMap = allProducts.stream().collect(Collectors.toMap(Product::getSku, Function.identity()));

        // 1. Создаем "шапку" плана
        ForecastPlan plan = new ForecastPlan();
        plan.setDate(forecastDate);
        plan.setCreatedAt(LocalDateTime.now());
        plan.setStatus(PlanStatus.DRAFT);

        // 2. Создаем строки производственного плана (ForecastItem)
        List<ForecastItem> forecastItems = predictions.stream()
                .map(prediction -> {
                    Product product = productMap.get(prediction.getSku());
                    if (product == null) return null;

                    ForecastItem item = new ForecastItem();
                    item.setPlan(plan);
                    item.setProduct(product);
                    item.setPredictedQuantity(prediction.getPredictedQuantity());
                    item.setApprovedQuantity(prediction.getPredictedQuantity()); // По умолчанию равно прогнозу
                    return item;
                })
                .filter(Objects::nonNull)
                .toList();
        plan.setForecastItems(forecastItems);

        // 3. Рассчитываем и создаем строки плана закупок (ProcurementItem)
        List<Long> productIdsInPlan = forecastItems.stream().map(fi -> fi.getProduct().getId()).toList();
        List<Recipe> recipes = recipeRepository.findAllByProductIds(productIdsInPlan);

        // Группируем рецепты по ID продукта для удобства
        Map<Long, List<Recipe>> recipesByProductId = recipes.stream()
                .collect(Collectors.groupingBy(r -> r.getProduct().getId()));

        // Агрегируем общее количество каждого ингредиента
        Map<Ingredient, Double> requiredIngredients = forecastItems.stream()
                .flatMap(forecastItem -> {
                    List<Recipe> itemRecipes = recipesByProductId.getOrDefault(forecastItem.getProduct().getId(), List.of());
                    return itemRecipes.stream().map(recipe ->
                            Map.entry(recipe.getIngredient(), recipe.getQuantity() * forecastItem.getApprovedQuantity())
                    );
                })
                .collect(Collectors.groupingBy(Map.Entry::getKey, Collectors.summingDouble(Map.Entry::getValue)));

        List<ProcurementItem> procurementItems = requiredIngredients.entrySet().stream()
                .map(entry -> {
                    ProcurementItem item = new ProcurementItem();
                    item.setPlan(plan);
                    item.setIngredient(entry.getKey());
                    item.setQuantity(entry.getValue());
                    return item;
                })
                .toList();
        plan.setProcurementItems(procurementItems);

        // 4. Сохраняем все в БД одной транзакцией
        forecastPlanRepository.save(plan);
        log.info("План на {} сохранен. Производственных позиций: {}. Закупочных позиций: {}",
                forecastDate, forecastItems.size(), procurementItems.size());
    }
}