package com.bakery.forecaster.mapper;

import com.bakery.forecaster.dto.view.ForecastItemViewDto;
import com.bakery.forecaster.dto.view.PlanViewDto;
import com.bakery.forecaster.dto.view.ProcurementItemViewDto;
import com.bakery.forecaster.model.ForecastItem;
import com.bakery.forecaster.model.ForecastPlan;
import com.bakery.forecaster.model.ProcurementItem;
import com.bakery.forecaster.model.enm.PlanStatus;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class PlanMapper {

    /**
     * Главный метод. Преобразует сущность ForecastPlan в DTO для отображения.
     * @param plan Сущность плана, загруженная из БД.
     * @return DTO, готовый для передачи в Thymeleaf.
     */
    public PlanViewDto toPlanViewDto(ForecastPlan plan) {
        if (plan == null) {
            return null; // Если план не найден, возвращаем null
        }

        // Преобразуем списки позиций с помощью приватных helper-методов
        List<ForecastItemViewDto> forecastItems = (plan.getForecastItems() != null)
                ? plan.getForecastItems().stream().map(this::toForecastItemViewDto).toList()
                : Collections.emptyList();

        List<ProcurementItemViewDto> procurementItems = (plan.getProcurementItems() != null)
                ? plan.getProcurementItems().stream().map(this::toProcurementItemViewDto).toList()
                : Collections.emptyList();

        // Флаг для UI: можно ли утверждать план? Только если он в статусе DRAFT.
        boolean canBeApproved = plan.getStatus() == PlanStatus.DRAFT;

        return new PlanViewDto(
                plan.getId(),
                plan.getDate(),
                plan.getStatus(),
                canBeApproved,
                forecastItems,
                procurementItems
        );
    }

    /**
     * Преобразует одну сущность ForecastItem в DTO.
     */
    private ForecastItemViewDto toForecastItemViewDto(ForecastItem item) {
        return new ForecastItemViewDto(
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getProduct().getSku(),
                item.getPredictedQuantity(),
                item.getApprovedQuantity()
        );
    }

    /**
     * Преобразует одну сущность ProcurementItem в DTO.
     */
    private ProcurementItemViewDto toProcurementItemViewDto(ProcurementItem item) {
        return new ProcurementItemViewDto(
                item.getIngredient().getName(),
                item.getQuantity(),
                item.getIngredient().getUnit()
        );
    }
}