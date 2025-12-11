package com.bakery.forecaster.service;

import com.bakery.forecaster.client.AccountingClient;
import com.bakery.forecaster.model.*;
import com.bakery.forecaster.model.enm.PlanStatus;
import com.bakery.forecaster.repository.ForecastPlanRepository;
import com.bakery.forecaster.repository.RecipeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PlanService {

    private final ForecastPlanRepository forecastPlanRepository;
    private final RecipeRepository recipeRepository;
    private final AccountingClient accountingClient;

    /**
     * Загружает план со всеми связанными данными в рамках ОДНОЙ транзакции.
     * Это решает проблему MultipleBagFetchException и LazyInitializationException.
     */
//    @Transactional(readOnly = true) // Транзакция только на чтение, это оптимизация
//    public Optional<ForecastPlan> findPlanWithDetails(LocalDate date) {
//        // 1. Находим "шапку" плана
//        Optional<ForecastPlan> planOpt = forecastPlanRepository.findByDate(date);
//
//        if (planOpt.isPresent()) {
//            ForecastPlan plan = planOpt.get();
//            // 2. ВРУЧНУЮ инициализируем коллекции, пока сессия открыта
//            plan.getForecastItems().size(); // Просто обращаемся к коллекции, Hibernate ее подгрузит
//            plan.getProcurementItems().size();
//        }
//
//        return planOpt;
//    }

    /**
     * Метод для UI: находит план по дате и подгружает все связанные данные.
     */
    @Transactional(readOnly = true)
    public Optional<ForecastPlan> findPlanByDateWithDetails(LocalDate date) {
        Optional<ForecastPlan> planOpt = forecastPlanRepository.findByDate(date);
        planOpt.ifPresent(this::initializePlanCollections);
        return planOpt;
    }

    /**
     * Метод для Update: находит план по ID и подгружает все связанные данные.
     */
    @Transactional(readOnly = true)
    public Optional<ForecastPlan> findPlanByIdWithDetails(Long planId) {
        Optional<ForecastPlan> planOpt = forecastPlanRepository.findById(planId);
        planOpt.ifPresent(this::initializePlanCollections);
        return planOpt;
    }

    /**
     * Обновляет план, пересчитывает закупки и ЯВНО СОХРАНЯЕТ результат.
     */
    @Transactional
    public void updateAndRecalculatePlan(Long planId, Map<Long, Integer> newQuantities) {
        log.info("Обновление плана ID: {}. Новые значения: {}", planId, newQuantities);

        ForecastPlan plan = forecastPlanRepository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("План с ID " + planId + " не найден."));

        // --- ДОБАВЛЯЕМ ПРОВЕРКУ СТАТУСА ---
        if (plan.getStatus() != PlanStatus.DRAFT) {
            log.warn("Попытка изменить утвержденный план ID: {}. Операция отклонена.", planId);
            // Можно выбросить исключение, но для UI-ориентированного метода достаточно просто ничего не делать
            return;
        }

        // Обновляем 'approvedQuantity'
        plan.getForecastItems().forEach(item -> {
            Integer newQuantity = newQuantities.get(item.getProduct().getId());
            if (newQuantity != null && newQuantity >= 0) {
                item.setApprovedQuantity(newQuantity);
            }
        });

        // Пересчитываем закупки
        recalculateProcurement(plan);

        // ЯВНО СОХРАНЯЕМ ИЗМЕНЕНИЯ
        forecastPlanRepository.save(plan);
        log.info("План ID: {} успешно обновлен и сохранен.", planId);
    }

    private void recalculateProcurement(ForecastPlan plan) {
        // Очищаем старый список закупок. orphanRemoval=true в сущности позаботится об удалении из БД.
        plan.getProcurementItems().clear();

        List<Long> productIds = plan.getForecastItems().stream()
                .map(item -> item.getProduct().getId())
                .toList();

        List<Recipe> recipes = recipeRepository.findAllByProductIds(productIds);

        Map<Long, List<Recipe>> recipesByProductId = recipes.stream()
                .collect(Collectors.groupingBy(r -> r.getProduct().getId()));

        // Агрегируем ингредиенты (та же логика, что и в OrchestratorService)
        Map<Ingredient, Double> requiredIngredients = plan.getForecastItems().stream()
                .flatMap(forecastItem -> {
                    List<Recipe> itemRecipes = recipesByProductId.getOrDefault(forecastItem.getProduct().getId(), List.of());
                    return itemRecipes.stream().map(recipe ->
                            Map.entry(recipe.getIngredient(), recipe.getQuantity() * forecastItem.getApprovedQuantity())
                    );
                })
                .collect(Collectors.groupingBy(Map.Entry::getKey, Collectors.summingDouble(Map.Entry::getValue)));

        // Создаем новые строки закупок
        List<ProcurementItem> newProcurementItems = requiredIngredients.entrySet().stream()
                .map(entry -> {
                    ProcurementItem item = new ProcurementItem();
                    item.setPlan(plan);
                    item.setIngredient(entry.getKey());
                    item.setQuantity(entry.getValue());
                    return item;
                })
                .toList();

        plan.getProcurementItems().addAll(newProcurementItems);
    }

    // Приватный helper-метод, чтобы избежать дублирования кода
    private void initializePlanCollections(ForecastPlan plan) {
        plan.getForecastItems().size();
        plan.getProcurementItems().size();
    }

    /**
     * Утверждает план, меняет его статус и инициирует отправку в систему бухучета.
     * @param planId ID плана.
     */
    @Transactional
    public boolean approvePlan(Long planId) {
        log.info("Утверждение плана ID: {}", planId);

        ForecastPlan plan = forecastPlanRepository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("План с ID " + planId + " не найден."));

        if (plan.getStatus() != PlanStatus.DRAFT) {
            log.warn("Попытка утвердить уже утвержденный или обработанный план ID: {}. Операция отклонена.", planId);
            return false;
        }

        // 1. Меняем статус
        plan.setStatus(PlanStatus.APPROVED);
        forecastPlanRepository.save(plan);
        log.info("План ID: {} переведен в статус APPROVED.", planId);

        // 2. Инициируем отправку в "1С"
        // Важно: Мы передаем полностью загруженный план, так как `accountingClient` захочет
        // посмотреть на `procurementItems` и связанные с ними `Ingredient`.
        // Поскольку метод @Transactional, все данные будут доступны.
        accountingClient.sendProcurementPlan(plan);

        return true;
    }
}