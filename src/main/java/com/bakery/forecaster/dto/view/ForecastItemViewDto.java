package com.bakery.forecaster.dto.view;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ForecastItemViewDto {

    private Long productId;
    private String productName;
    private String productSku;
    private Integer predictedQuantity;
    private Integer approvedQuantity;
}