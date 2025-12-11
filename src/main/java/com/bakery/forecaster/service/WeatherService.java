package com.bakery.forecaster.service;

import com.bakery.forecaster.client.WeatherClient;
import com.bakery.forecaster.dto.DailyWeatherForecastDto;
import com.bakery.forecaster.mapper.WeatherMapper; // <-- ИМПОРТ
import com.bakery.forecaster.service.mockweather.dto.OpenWeatherResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class WeatherService {

    private final WeatherClient weatherClient;
    private final WeatherMapper weatherMapper; // <-- ДОБАВИЛИ МАППЕР

    // Используем ручной конструктор, раз Lombok не работает
    public WeatherService(WeatherClient weatherClient, WeatherMapper weatherMapper) {
        this.weatherClient = weatherClient;
        this.weatherMapper = weatherMapper;
    }

    /**
     * Получает прогноз погоды на завтра в простом внутреннем формате.
     * Оркестрирует вызов клиента и преобразование ответа.
     */
    public DailyWeatherForecastDto getForecastForTomorrow() {
        log.info("Going to FETCH forecast for tomorrow");
        // 1. Сходить за "сырыми" данными
        OpenWeatherResponseDto rawForecast = weatherClient.fetchWeatherForecast();

        // 2. Отдать "сырые" данные мапперу для преобразования
        return weatherMapper.toDailyForecastDto(rawForecast);
    }
}