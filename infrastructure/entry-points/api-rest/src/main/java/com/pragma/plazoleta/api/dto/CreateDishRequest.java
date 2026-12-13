package com.pragma.plazoleta.api.dto;

import com.pragma.plazoleta.api.constants.ValidationConstants;
import com.pragma.plazoleta.model.constants.ErrorMessages;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreateDishRequest(
        @NotBlank(message = ValidationConstants.NAME_REQUIRED)
        String nombre,
        @NotNull(message = ValidationConstants.PRICE_REQUIRED)
        @Positive(message = ErrorMessages.INVALID_PRICE)
        @Digits(integer = 9, fraction = 0, message = ValidationConstants.PRICE_INTEGER)
        BigDecimal precio,
        @NotBlank(message = ValidationConstants.DESCRIPTION_REQUIRED)
        String descripcion,
        @NotBlank(message = ValidationConstants.IMAGE_REQUIRED)
        String urlImagen,
        @NotNull(message = ValidationConstants.CATEGORY_REQUIRED)
        Long idCategoria,
        @NotNull(message = ValidationConstants.RESTAURANT_REQUIRED)
        Long idRestaurante
) {
}
