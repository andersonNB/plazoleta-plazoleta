package com.pragma.plazoleta.api.dto;

import com.pragma.plazoleta.api.constants.ValidationConstants;
import jakarta.validation.constraints.NotNull;

public record ChangeDishStatusRequest(
        @NotNull(message = ValidationConstants.STATUS_REQUIRED)
        Boolean activo
) {
}
