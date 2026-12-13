package com.pragma.plazoleta.api.dto;

import com.pragma.plazoleta.api.constants.ValidationConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CreateRestaurantRequest(
        @NotBlank(message = ValidationConstants.NAME_REQUIRED)
        @Pattern(regexp = ValidationConstants.NOT_ONLY_NUMBERS, message = ValidationConstants.NAME_NOT_ONLY_NUMBERS)
        String nombre,
        @NotBlank(message = ValidationConstants.NIT_REQUIRED)
        @Pattern(regexp = ValidationConstants.ONLY_NUMBERS, message = ValidationConstants.NIT_NUMERIC)
        String nit,
        @NotBlank(message = ValidationConstants.ADDRESS_REQUIRED)
        String direccion,
        @NotBlank(message = ValidationConstants.PHONE_REQUIRED)
        @Pattern(regexp = ValidationConstants.PHONE, message = ValidationConstants.PHONE_FORMAT)
        String telefono,
        @NotBlank(message = ValidationConstants.LOGO_REQUIRED)
        String urlLogo,
        @NotNull(message = ValidationConstants.OWNER_REQUIRED)
        Long idPropietario
) {
}
