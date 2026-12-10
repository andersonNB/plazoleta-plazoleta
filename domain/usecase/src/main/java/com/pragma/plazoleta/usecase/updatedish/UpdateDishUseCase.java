package com.pragma.plazoleta.usecase.updatedish;

import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.model.exception.ForbiddenException;
import com.pragma.plazoleta.model.exception.NotFoundException;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UpdateDishUseCase {

    private final DishRepository dishRepository;
    private final RestaurantRepository restaurantRepository;

    public Dish execute(Long id, Integer precio, String descripcion, Long idPropietario) {
        Dish dish = dishRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("El plato no existe"));

        Restaurant restaurant = restaurantRepository.findById(dish.getIdRestaurante())
                .orElseThrow(() -> new NotFoundException("El restaurante no existe"));


        if(!restaurant.getIdPropietario().equals(idPropietario)){
            throw new ForbiddenException("No eres el propietario de este restaurante");
        }

        Dish update = dish.toBuilder()
                .precio(precio)
                .descripcion(descripcion)
                .build();


        return dishRepository.save(update);
    }

}
