package com.pragma.plazoleta.api.dto;

import com.pragma.plazoleta.model.restaurant.Restaurant;

public record RestaurantResponse(Long id, String nombre, String nit, String direccion, String telefono,
                                 String urlLogo, Long idPropietario) {
    public static RestaurantResponse from(Restaurant restaurant) {
        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getNombre(),
                restaurant.getNit(),
                restaurant.getDireccion(),
                restaurant.getTelefono(),
                restaurant.getUrlLogo(),
                restaurant.getIdPropietario()
        );
    }
}
