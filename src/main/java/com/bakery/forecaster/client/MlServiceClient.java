package com.bakery.forecaster.client;

import com.bakery.forecaster.dto.ml.MlPredictRequestItemDto;
import com.bakery.forecaster.dto.ml.MlPredictResponseItemDto;
import com.bakery.forecaster.dto.ml.MlRetrainRequestDto;
import com.bakery.forecaster.dto.ml.MlSaleDataDto;
import com.fasterxml.jackson.annotation.JsonValue;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
public class MlServiceClient {

    private final WebClient webClient;
    private final String mlServiceUrl;
//    private final String callbackBaseUrl;

    // Внедряем WebClient и значения из application.yml
    public MlServiceClient(WebClient webClient,
                           @Value("${integration.ml-service.url}") String mlServiceUrl
//                           ,@Value("${integration.callback-base-url}") String callbackBaseUrl
    ) {
        this.webClient = webClient;
        this.mlServiceUrl = mlServiceUrl;
//        this.callbackBaseUrl = callbackBaseUrl;
    }

    /**
     * Асинхронно отправляет запрос на дообучение модели.
     * Не блокирует поток, просто "выстреливает" запрос.
     * @param requestBody MlRetrainRequestDto.
     */
    public CompletableFuture<Void> startRetraining(MlRetrainRequestDto requestBody) {
        log.info("Отправка запроса на дообучение модели...");
        log.info("Отправляемый DTO: {}", requestBody);

        return webClient.post()
                .uri(mlServiceUrl + "/api/v1/retrain")
                .bodyValue(requestBody)
                .retrieve()
                .toBodilessEntity()
                .toFuture() // Преобразуем Mono (из WebFlux) в CompletableFuture
                .thenAccept(response -> { // Выполнится при успехе (статус 2xx)
                    log.info("ML-сервис принял запрос на обучение. Статус: {}", response.getStatusCode());
                })
                .exceptionally(error -> { // Выполнится при любой ошибке (сети, статус 4xx/5xx)
                    log.error("Ошибка при отправке запроса на обучение в ML-сервис!", error);
                    // Важно: перевыбрасываем исключение, чтобы CompletableFuture завершился с ошибкой
                    throw new RuntimeException("ML Service communication failed", error);
                });
    }

    /**
     * Синхронно запрашивает прогноз у ML-сервиса.
     * Блокирует поток до получения ответа.
     * @param requestItems Список товаров с контекстом для прогноза.
     * @return Список DTO с прогнозами.
     */
    public List<MlPredictResponseItemDto> getPrediction(List<MlPredictRequestItemDto> requestItems) {
        log.info("Отправка запроса на получение прогноза от ML-сервиса. Товаров: {}", requestItems.size());
        log.info("Request to predict: {}", requestItems);

        try {
            return webClient.post()
                    .uri(mlServiceUrl + "/api/v1/predict")
                    .bodyValue(requestItems)
                    .retrieve()
                    .bodyToFlux(MlPredictResponseItemDto.class) // Ожидаем список объектов
                    .collectList()
                    .block(); // Блокируем и ждем результат
        } catch (Exception e) {
            log.error("Не удалось получить прогноз от ML-сервиса!", e);
            // В реальном приложении здесь можно выбросить кастомное исключение
            return List.of(); // Возвращаем пустой список в случае ошибки
        }
    }
}