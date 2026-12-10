package com.pragma.plazoleta.api.dto;

import jakarta.validation.constraints.NotNull;

public record RegisterEmployeeRequest(

        @NotNull(message = "El id del empleado es obligatorio")
        Long idEmpleado

) {
}
