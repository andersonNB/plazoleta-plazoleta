package com.pragma.plazoleta.api.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record UpdateDishRequest(
        @NotNull(message = "El precio es obligatorio")
        @Positive(message = "El precio debe ser mayor que 0")
        @Digits(integer = 9, fraction = 0, message = "El precio debe ser un número entero")
        BigDecimal precio,
        @NotBlank(message = "La descripción es obligatoria")
        String descripcion
) {
}
