package com.pragma.plazoleta.api.dto;

import com.pragma.plazoleta.api.constants.ValidationConstants;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CreateOrderRequest(
        @NotNull(message = ValidationConstants.RESTAURANT_REQUIRED)
        Long idRestaurante,
        @NotEmpty(message = ValidationConstants.DISHES_REQUIRED)
        List<@Valid OrderDishRequest> platos
) {
}
