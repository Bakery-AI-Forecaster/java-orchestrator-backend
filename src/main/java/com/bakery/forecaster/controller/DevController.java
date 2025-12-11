package com.bakery.forecaster.controller;

import com.bakery.forecaster.dto.DailyWeatherForecastDto;
import com.bakery.forecaster.service.OrchestratorService;
import com.bakery.forecaster.service.SalesHistoryService;
import com.bakery.forecaster.service.WeatherService;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/dev")
@RequiredArgsConstructor
@Tag(name = "Инструменты разработчика", description = "Эндпоинты для отладки и ручного запуска процессов")
public class DevController {

    private final SalesHistoryService salesHistoryService;
    private final WeatherService weatherService;
    private final OrchestratorService orchestratorService;

    /**
     * Вручную запускает процесс загрузки данных о продажах за указанный день.
     * POST http://localhost:8080/api/dev/load-sales?date=2025-05-19
     */
    @PostMapping("/load-sales")
    @Operation(summary = "Загрузить историю продаж за 1 день",
            description = "Имитирует получение данных от POS и сохраняет их в БД (fact_sale)")
    public String loadSalesForDate(
            @Parameter(description = "Дата, за которую нужно сгенерировать продажи", example = "2025-12-10")
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        salesHistoryService.fetchAndSaveSales(date);
        return "Загрузка данных о продажах за " + date + " запущена. Смотрите логи.";
    }

    /**
     * Ручной запуск получения погоды
     * GET http://localhost:8080/api/dev/weather-check
     */
    @GetMapping("/weather-check")
    @Hidden
    public DailyWeatherForecastDto checkWeather() {
        return weatherService.getForecastForTomorrow();
    }

    /**
     * Запускает полный ночной процесс (Фаза 1) для указанной даты.
     * POST http://localhost:8080/api/dev/trigger-nightly-job?date=2025-05-20
     */
    @PostMapping("/trigger-nightly-job")
    @Operation(summary = "Запустить полный ночной процесс",
            description = "Запускает Фазу 1 (сбор продаж и отправка на дообучение)")
    public String triggerNightlyJob(
            @Parameter(description = "Дата, НА которую будет строиться план", example = "2025-12-11")
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        orchestratorService.startNightlyProcess(date);
        return "Ночной процесс для даты " + date + " запущен в фоновом режиме. Смотрите логи.";
    }
}