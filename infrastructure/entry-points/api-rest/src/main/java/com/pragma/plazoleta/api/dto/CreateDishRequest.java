package com.pragma.plazoleta.api.dto;

import com.pragma.plazoleta.api.constants.ValidationConstants;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateDishRequest(
        String nombre,

        // Se valida aquí porque hay que convertir BigDecimal a Integer antes de llegar al dominio.
        @NotNull(message = ValidationConstants.PRICE_REQUIRED)
        @Digits(integer = 9, fraction = 0, message = ValidationConstants.PRICE_INTEGER)
        BigDecimal precio,

        String descripcion,
        String urlImagen,
        Long idCategoria,
        Long idRestaurante
) {
}
