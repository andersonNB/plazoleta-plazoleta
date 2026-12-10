package com.pragma.plazoleta.api.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreateDishRequest(
        @NotBlank(message = "El nombre es obligatorio")
        String nombre,
        @NotNull(message = "El precio es obligatorio")
        @Positive(message = "El precio debe ser mayor que 0")
        @Digits(integer = 9, fraction = 0, message = "El precio debe ser un número entero")
        BigDecimal precio,
        @NotBlank(message = "La descripción es obligatoria")
        String descripcion,
        @NotBlank(message = "La URL de la imagen es obligatoria")
        String urlImagen,
        @NotNull(message = "La categoría es obligatoria")
        Long idCategoria,
        @NotNull(message = "El restaurante es obligatorio")
        Long idRestaurante
) {
}
