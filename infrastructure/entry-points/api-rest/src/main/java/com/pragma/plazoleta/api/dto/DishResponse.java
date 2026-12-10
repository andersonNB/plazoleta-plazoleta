package com.pragma.plazoleta.api.dto;

import com.pragma.plazoleta.model.dish.Dish;

public record DishResponse(
        Long id,
        String nombre,
        Integer precio,
        String descripcion,
        String urlImagen,
        Long idCategoria,
        Long idRestaurante,
        Boolean activo
) {


    public static DishResponse from(Dish dish) {

        return new DishResponse(dish.getId(),
                dish.getNombre(),
                dish.getPrecio(),
                dish.getDescripcion(),
                dish.getUrlImagen(),
                dish.getIdCategoria(),
                dish.getIdRestaurante(),
                dish.getActivo());

    }

}
