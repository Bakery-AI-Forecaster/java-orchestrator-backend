package com.bakery.forecaster.dto.ml;
import com.bakery.forecaster.service.mockpos.WeatherType;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MlSaleDataDto {

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate date;
    private String sku;
    private BigDecimal price;

    @JsonProperty("is_promo")
    private Integer isPromo;

    private Integer temperature;

    @JsonProperty("weather_type")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private WeatherType weatherType;

    @JsonProperty("is_holiday")
    private Integer isHoliday;

    @JsonProperty("quantity_sold")
    private Integer quantitySold;
}