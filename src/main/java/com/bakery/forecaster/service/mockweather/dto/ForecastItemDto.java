package com.bakery.forecaster.service.mockweather.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
public class ForecastItemDto {

    @JsonProperty("dt_txt")
    private String dateTime;

    @JsonProperty("main")
    private MainInfoDto mainInfo;

    @JsonProperty("weather")
    private List<WeatherInfoDto> weather;
}