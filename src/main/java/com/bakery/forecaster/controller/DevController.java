package com.bakery.forecaster.controller;

import com.bakery.forecaster.dto.DailyWeatherForecastDto;
import com.bakery.forecaster.service.OrchestratorService;
import com.bakery.forecaster.service.SalesHistoryService;
import com.bakery.forecaster.service.WeatherService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/dev")
@RequiredArgsConstructor
public class DevController {

    private final SalesHistoryService salesHistoryService;
    private final WeatherService weatherService;
    private final OrchestratorService orchestratorService;

    /**
     * Вручную запускает процесс загрузки данных о продажах за указанный день.
     * POST http://localhost:8080/api/dev/load-sales?date=2025-05-19
     */
    @PostMapping("/load-sales")
    public String loadSalesForDate(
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
    public DailyWeatherForecastDto checkWeather() {
        return weatherService.getForecastForTomorrow();
    }

    /**
     * Запускает полный ночной процесс (Фаза 1) для указанной даты.
     * POST http://localhost:8080/api/dev/trigger-nightly-job?date=2025-05-20
     */
    @PostMapping("/trigger-nightly-job")
    public String triggerNightlyJob(
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        orchestratorService.startNightlyProcess(date);
        return "Ночной процесс для даты " + date + " запущен в фоновом режиме. Смотрите логи.";
    }
}