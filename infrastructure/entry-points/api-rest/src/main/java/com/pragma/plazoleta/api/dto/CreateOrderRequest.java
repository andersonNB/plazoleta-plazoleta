package com.pragma.plazoleta.api.dto;

import com.pragma.plazoleta.api.constants.ValidationConstants;
import com.pragma.plazoleta.model.constants.ErrorMessages;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CreateOrderRequest(
        Long idRestaurante,

        // Se valida aquí porque ApiRest recorre la lista para convertirla; con null fallaría antes del dominio.
        @NotNull(message = ErrorMessages.DISHES_REQUIRED)
        List<@NotNull(message = ValidationConstants.ORDER_DISH_REQUIRED) @Valid OrderDishRequest> platos
) {
}
