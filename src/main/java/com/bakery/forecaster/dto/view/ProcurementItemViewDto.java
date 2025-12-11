package com.bakery.forecaster.dto.view;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProcurementItemViewDto {

    private String ingredientName;
    private Double quantity;
    private String unit;
}