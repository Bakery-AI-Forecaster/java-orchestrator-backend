package com.bakery.forecaster.dto.ml;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MlRetrainRequestDto {

    @JsonProperty("callback_url")
    private String callbackUrl;

    @JsonProperty("new_sales_data")
    private List<MlSaleDataDto> newSalesData;
}