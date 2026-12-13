package com.pragma.plazoleta.api.dto;

import com.pragma.plazoleta.api.constants.ValidationConstants;
import jakarta.validation.constraints.NotNull;

public record RegisterEmployeeRequest(

        @NotNull(message = ValidationConstants.EMPLOYEE_REQUIRED)
        Long idEmpleado

) {
}
