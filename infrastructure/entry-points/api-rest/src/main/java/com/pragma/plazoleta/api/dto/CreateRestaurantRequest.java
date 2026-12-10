package com.pragma.plazoleta.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CreateRestaurantRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Pattern(regexp = "^(?!\\d+$).+$", message = "El nombre no puede ser solo números")
        String nombre,
        @NotBlank(message = "El NIT es obligatorio")
        @Pattern(regexp = "^\\d+$", message = "El NIT debe ser numérico")
        String nit,
        @NotBlank(message = "La dirección es obligatoria")
        String direccion,
        @NotBlank(message = "El teléfono es obligatorio")
        @Pattern(regexp = "^\\+?\\d{1,12}$", message = "El teléfono debe tener máximo 13 caracteres y puede iniciar con +")
        String telefono,
        @NotBlank(message = "La URL del logo es obligatoria")
        String urlLogo,
        @NotNull(message = "El id del propietario es obligatorio")
        Long idPropietario
) {
}
