package com.pragma.plazoleta.usecase.createdish;

import com.pragma.plazoleta.model.category.gateways.CategoryRepository;
import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.model.exception.ForbiddenException;
import com.pragma.plazoleta.model.exception.NotFoundException;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateDishUseCase {

    private final DishRepository dishRepository;
    private final RestaurantRepository restaurantRepository;
    private final CategoryRepository categoryRepository;


    public Dish execute(Dish dish, Long idPropietario) {

     Restaurant restaurant = restaurantRepository.findById(dish.getIdRestaurante()).orElseThrow(() -> new NotFoundException("El restaurante no existe"));


        if(!restaurant.getIdPropietario().equals(idPropietario)){
            throw new ForbiddenException("No eres el propietario de este restaurante");
        }


        categoryRepository.findById(dish.getIdCategoria()).orElseThrow(() -> new NotFoundException("La categoría no existe"));

        Dish newDish = dish.toBuilder().activo(true).build();

        return dishRepository.save(newDish);

    }

}
