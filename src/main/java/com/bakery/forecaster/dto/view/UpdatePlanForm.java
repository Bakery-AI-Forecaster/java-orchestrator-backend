package com.bakery.forecaster.dto.view;

import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Map;

/**
 * DTO, представляющий данные из HTML-формы редактирования плана.
 * Используем Map, чтобы гибко принимать данные от Thymeleaf.
 */
@Data
@NoArgsConstructor
public class UpdatePlanForm {

    private Map<Long, Integer> quantities;
}