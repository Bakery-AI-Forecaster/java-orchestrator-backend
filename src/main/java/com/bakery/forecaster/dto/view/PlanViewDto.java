package com.bakery.forecaster.dto.view;

import com.bakery.forecaster.model.enm.PlanStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlanViewDto {

    private Long id;
    private LocalDate date;
    private PlanStatus status;
    private boolean canBeApproved; // Флаг, чтобы знать, можно ли нажимать кнопку "Утвердить"
    private List<ForecastItemViewDto> forecastItems;
    private List<ProcurementItemViewDto> procurementItems;
}