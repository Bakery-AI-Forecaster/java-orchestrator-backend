package com.bakery.forecaster.service.mockweather;

import com.bakery.forecaster.service.mockweather.dto.OpenWeatherResponseDto;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/mock/weather")
@RequiredArgsConstructor
@Slf4j
@Hidden
public class WeatherMockController {
    private final WeatherMockGenerator weatherMockGenerator;

    @GetMapping("/forecast")
    public OpenWeatherResponseDto getForecast() {
        // В реальном API здесь были бы параметры lat/lon, мы их игнорируем
        log.info("Executed GET: /weather/forecast for {}", LocalDate.now());
        return weatherMockGenerator.generateForecast(LocalDate.now());
    }
}