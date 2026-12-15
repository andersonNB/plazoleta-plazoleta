package com.pragma.plazoleta.api.dto;

import com.pragma.plazoleta.api.constants.ValidationConstants;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record OrderDishRequest(
        Long idPlato,

        // Se valida aquí porque hay que convertir BigDecimal a Integer antes de llegar al dominio.
        @NotNull(message = ValidationConstants.QUANTITY_REQUIRED)
        @Digits(integer = 9, fraction = 0, message = ValidationConstants.QUANTITY_INTEGER)
        BigDecimal cantidad
) {
}
