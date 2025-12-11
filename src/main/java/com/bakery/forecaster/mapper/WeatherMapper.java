package com.bakery.forecaster.mapper;

import com.bakery.forecaster.dto.DailyWeatherForecastDto;
import com.bakery.forecaster.service.mockpos.WeatherType;
import com.bakery.forecaster.service.mockweather.dto.OpenWeatherResponseDto;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class WeatherMapper {

    /**
     * Преобразует "сырой" ответ от Weather API в наш внутренний, простой DTO.
     * Выполняет всю логику агрегации и маппинга.
     * @param rawForecast Ответ от клиента (например, OpenWeatherResponseDto).
     * @return Упрощенный DTO для использования внутри нашего приложения.
     */
    public DailyWeatherForecastDto toDailyForecastDto(OpenWeatherResponseDto rawForecast) {
        if (rawForecast == null || rawForecast.getList() == null || rawForecast.getList().isEmpty()) {
            // Возвращаем "безопасное" значение по умолчанию, если API ничего не вернуло
            return new DailyWeatherForecastDto(15, WeatherType.Cloudy);
        }

        // 1. Считаем среднюю дневную температуру (с 9 до 18)
        double avgTemp = rawForecast.getList().stream()
                .filter(item -> {
                    int hour = Integer.parseInt(item.getDateTime().substring(11, 13));
                    return hour >= 9 && hour <= 18;
                })
                .mapToDouble(item -> item.getMainInfo().getTemp())
                .average()
                .orElse(10.0); // Значение по умолчанию на случай, если данных за день нет

        // 2. Находим самый частый тип погоды за весь день
        String predominantWeatherStr = rawForecast.getList().stream()
                .map(item -> item.getWeather().get(0).getMain())
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Clouds"); // "Clouds" как значение по умолчанию

        // 3. Маппим строку в наш Enum
        WeatherType predominantWeather = mapStringToWeatherType(predominantWeatherStr);

        return new DailyWeatherForecastDto((int) Math.round(avgTemp), predominantWeather);
    }

    /**
     * Преобразует строковое представление погоды от OpenWeatherMap в наш внутренний Enum.
     * @param openWeatherMain "Rain", "Snow", "Clear", "Clouds" и т.д.
     * @return Наш внутренний WeatherType.
     */
    private WeatherType mapStringToWeatherType(String openWeatherMain) {
        if (openWeatherMain == null) {
            return WeatherType.Cloudy;
        }
        return switch (openWeatherMain.toLowerCase()) {
            case "rain" -> WeatherType.Rainy;
            case "snow" -> WeatherType.Snowy;
            case "clear" -> WeatherType.Sunny;
            default -> WeatherType.Cloudy; // "Clouds", "Mist", "Haze" и т.д. будут облачными
        };
    }
}