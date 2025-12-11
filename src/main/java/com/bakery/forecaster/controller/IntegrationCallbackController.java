package com.bakery.forecaster.controller;

import com.bakery.forecaster.dto.ml.MlCallbackPayloadDto;
import com.bakery.forecaster.service.OrchestratorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/integration")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Интеграционные Webhooks", description = "Эндпоинты, которые вызываются внешними системами")
public class IntegrationCallbackController {

    private final OrchestratorService orchestratorService;

    /**
     * Принимает webhook (callback) от ML-сервиса по завершении обучения.
     * @param payload DTO с результатами обучения.
     * @return 200 OK в случае успешного приема.
     */
    @PostMapping("/model-callback")
    @Operation(summary = "Callback от ML-сервиса",
            description = "Принимает результат асинхронного обучения модели и запускает Фазу 2 (получение прогноза)")
    public ResponseEntity<Void> handleModelCallback(@RequestBody MlCallbackPayloadDto payload) {
        log.info("Получен callback от ML-сервиса. Статус: {}, Сообщение: {}", payload.getStatus(), payload.getMessage());

        // Делегируем всю дальнейшую логику Оркестратору
        orchestratorService.handleTrainingCompletion(payload);

        // Вне зависимости от результата, отвечаем 200 OK, чтобы ML-сервис понял, что мы получили сигнал.
        // Если бы мы вернули 500, он мог бы попытаться отправить callback повторно.
        return ResponseEntity.ok().build();
    }
}