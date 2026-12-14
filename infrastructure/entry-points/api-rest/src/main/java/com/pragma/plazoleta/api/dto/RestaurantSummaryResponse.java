package com.pragma.plazoleta.api.dto;

import com.pragma.plazoleta.model.restaurant.Restaurant;

public record RestaurantSummaryResponse(String nombre, String urlLogo) {

    public static RestaurantSummaryResponse from(Restaurant restaurant) {

        return new RestaurantSummaryResponse(restaurant.getNombre(), restaurant.getUrlLogo());
    }

}
