package com.pragma.plazoleta.api.dto;

public record CreateRestaurantRequest(
        String nombre,
        String nit,
        String direccion,
        String telefono,
        String urlLogo,
        Long idPropietario
) {
}
