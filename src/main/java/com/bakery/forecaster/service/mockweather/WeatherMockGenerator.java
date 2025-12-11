package com.bakery.forecaster.service.mockweather;
import com.bakery.forecaster.service.mockweather.dto.*;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
@Component
public class WeatherMockGenerator {

    private static final DateTimeFormatter DT_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public OpenWeatherResponseDto generateForecast(LocalDate date) {
        LocalDate forecastDate = date;
        OpenWeatherResponseDto response = new OpenWeatherResponseDto();
        List<ForecastItemDto> forecastItems = new ArrayList<>();

        // Генерируем погоду на 8 временных слотов (каждые 3 часа)
        for (int hour = 0; hour < 24; hour += 3) {
            ForecastItemDto item = new ForecastItemDto();
            item.setDateTime(forecastDate.atTime(hour, 0).format(DT_FORMATTER));

            // Температура колеблется в течение дня
            double temp = generateTemperature(forecastDate, hour);
            MainInfoDto mainInfo = new MainInfoDto();
            mainInfo.setTemp(temp);
            item.setMainInfo(mainInfo);

            // Тип погоды (упрощенно, пусть будет одинаковый для всего дня)
            String weatherType = getWeatherType(forecastDate);
            WeatherInfoDto weatherInfo = new WeatherInfoDto();
            weatherInfo.setMain(weatherType);
            item.setWeather(List.of(weatherInfo));

            forecastItems.add(item);
        }
        response.setList(forecastItems);
        return response;
    }

    private double generateTemperature(LocalDate date, int hour) {
        int month = date.getMonthValue();
        int baseTemp;
        if (month >= 6 && month <= 8) baseTemp = 22; // Лето
        else if (month >= 3 && month <= 5) baseTemp = 12; // Весна
        else if (month >= 9 && month <= 11) baseTemp = 8; // Осень
        else baseTemp = -5; // Зима

        // Ночью холоднее, днем теплее
        double hourModifier = -Math.cos(Math.toRadians(hour * 15)) * 5; // Простая синусоида
        return baseTemp + hourModifier + ThreadLocalRandom.current().nextDouble(-2, 2);
    }

    private String getWeatherType(LocalDate date) {
        int month = date.getMonthValue();
        double r = ThreadLocalRandom.current().nextDouble();
        if (month == 12 || month == 1 || month == 2) return r < 0.5 ? "Snow" : "Clear";
        if (month == 10 || month == 11 || month == 3 || month == 4) return r < 0.4 ? "Rain" : "Clouds";
        return r < 0.6 ? "Clear" : "Clouds"; // Лето
    }
}