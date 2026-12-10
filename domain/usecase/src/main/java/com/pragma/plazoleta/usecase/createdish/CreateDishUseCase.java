package com.pragma.plazoleta.usecase.createdish;

import com.pragma.plazoleta.model.category.gateways.CategoryRepository;
import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.model.exception.NotFoundException;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateDishUseCase {

    private final DishRepository dishRepository;
    private final RestaurantRepository restaurantRepository;
    private final CategoryRepository categoryRepository;


    public Dish execute(Dish dish) {

        restaurantRepository.findById(dish.getIdRestaurante()).orElseThrow(() -> new NotFoundException("El restaurante no existe"));

        categoryRepository.findByid(dish.getIdCategoria()).orElseThrow(() -> new NotFoundException("La categoría no existe"));

        Dish newDish = dish.toBuilder().activo(true).build();

        return dishRepository.save(newDish);

    }

}
