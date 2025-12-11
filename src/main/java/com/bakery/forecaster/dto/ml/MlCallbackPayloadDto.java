package com.bakery.forecaster.dto.ml;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class MlCallbackPayloadDto {

    private String status; // "SUCCESS" или "ERROR"
    private MlMetricsDto metrics;
    private String message;
}