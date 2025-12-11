package com.bakery.forecaster.dto.ml;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class MlPredictResponseItemDto {

    private String sku;

    @JsonProperty("predicted_quantity")
    private Integer predictedQuantity;
}