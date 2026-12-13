package com.pragma.plazoleta.api.dto;

import com.pragma.plazoleta.api.constants.ValidationConstants;
import com.pragma.plazoleta.model.constants.ErrorMessages;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record UpdateDishRequest(
        @NotNull(message = ValidationConstants.PRICE_REQUIRED)
        @Positive(message = ErrorMessages.INVALID_PRICE)
        @Digits(integer = 9, fraction = 0, message = ValidationConstants.PRICE_INTEGER)
        BigDecimal precio,
        @NotBlank(message = ValidationConstants.DESCRIPTION_REQUIRED)
        String descripcion
) {
}
