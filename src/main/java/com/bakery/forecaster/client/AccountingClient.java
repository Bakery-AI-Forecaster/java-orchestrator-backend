package com.bakery.forecaster.client;

import com.bakery.forecaster.model.ForecastPlan;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Mock-клиент для имитации отправки данных в систему 1С-Бухгалтерия.
 */
@Component
@Slf4j
public class AccountingClient {

    public void sendProcurementPlan(ForecastPlan plan) {
        // В реальном мире здесь была бы сложная логика:
        // 1. Преобразование нашего плана в XML/JSON формат, понятный 1С.
        // 2. Отправка SOAP/REST запроса.
        // 3. Обработка ответа.

        // Мы же просто логируем факт вызова.
        log.info(">>> [ИНТЕГРАЦИЯ С 1С] Отправка плана закупок ID: {} на дату: {}", plan.getId(), plan.getDate());
        plan.getProcurementItems().forEach(item -> {
            log.info(">>> [1С] - Позиция: {}, Количество: {}, Ед.изм.: {}",
                    item.getIngredient().getName(),
                    String.format("%.3f", item.getQuantity()), // Форматируем до 3 знаков
                    item.getIngredient().getUnit());
        });
        log.info(">>> [ИНТЕГРАЦИЯ С 1С] План успешно отправлен.");
    }
}