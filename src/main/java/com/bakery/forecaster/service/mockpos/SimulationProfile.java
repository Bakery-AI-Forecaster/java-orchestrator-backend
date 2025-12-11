package com.bakery.forecaster.service.mockpos;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SimulationProfile {
    private int baseDemand;          // Базовый спрос
    private double weatherSensitivity; // Чувствительность к плохой погоде (0.0 - 1.0)
    private double holidayBoost;     // Множитель в праздники
    private double promoLift;        // Множитель в промо
}