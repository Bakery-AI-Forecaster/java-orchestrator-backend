package com.bakery.forecaster.service.mockpos;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PosSaleDto {

    private LocalDate date;
    private String sku;
    private BigDecimal price;

    @JsonProperty("is_promo")
    private Integer isPromo;      // 1 или 0

    private Integer temperature;

    @JsonProperty("weather_type")
    private WeatherType weatherType;

    @JsonProperty("is_holiday")
    private Integer isHoliday;    // 1 или 0

    @JsonProperty("quantity_sold")
    private Integer quantitySold;
}