package com.bakery.forecaster.service.mockweather.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
public class OpenWeatherResponseDto {

    @JsonProperty("list")
    private List<ForecastItemDto> list;
}