package com.bakery.forecaster.dto;

import com.bakery.forecaster.service.mockpos.WeatherType;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DailyWeatherForecastDto {

    private int averageTemperature;
    private WeatherType predominantWeather;
}