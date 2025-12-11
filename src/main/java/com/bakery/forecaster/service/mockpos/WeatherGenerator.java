package com.bakery.forecaster.service.mockpos;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class WeatherGenerator {

    public record WeatherState(int temperature, WeatherType type) {}

    public WeatherState generate(LocalDate date) {
        int month = date.getMonthValue();
        double r = ThreadLocalRandom.current().nextDouble();
        WeatherType type;
        int temp;

        if (month == 10 || month == 11 || month == 3 || month == 4) { // Осень/Весна
            if (r < 0.4) type = WeatherType.Rainy;
            else if (r < 0.8) type = WeatherType.Cloudy;
            else type = WeatherType.Sunny;
            temp = ThreadLocalRandom.current().nextInt(5, 16);
        } else if (month == 12 || month == 1 || month == 2) { // Зима
            if (r < 0.5) type = WeatherType.Snowy;
            else if (r < 0.8) type = WeatherType.Cloudy;
            else type = WeatherType.Sunny;
            temp = ThreadLocalRandom.current().nextInt(-15, 1);
        } else { // Лето
            if (r < 0.6) type = WeatherType.Sunny;
            else if (r < 0.9) type = WeatherType.Cloudy;
            else type = WeatherType.Rainy;
            temp = ThreadLocalRandom.current().nextInt(18, 31);
        }
        return new WeatherState(temp, type);
    }
}