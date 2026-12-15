package com.pragma.plazoleta.api.dto;

import com.pragma.plazoleta.api.constants.ValidationConstants;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderDishRequest(
        @NotNull(message = ValidationConstants.DISH_ID_REQUIRED)
        Long idPlato,
        @NotNull(message = ValidationConstants.QUANTITY_REQUIRED)
        @Positive(message = ValidationConstants.QUANTITY_POSITIVE)
        Integer cantidad
) {
}
