package com.pragma.plazoleta.usecase.listdishes;

import com.pragma.plazoleta.model.commons.PageResult;
import com.pragma.plazoleta.model.constants.ErrorMessages;
import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.model.exception.NotFoundException;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ListDishesUseCase {

    private final DishRepository dishRepository;
    private final RestaurantRepository restaurantRepository;


    public PageResult<Dish> execute(Long idRestaurante, Long idCategoria, int page, int size) {
        PageResult.validate(page, size);

        if (restaurantRepository.findById(idRestaurante).isEmpty()) {
            throw new NotFoundException(ErrorMessages.RESTAURANT_NOT_FOUND);
        }

        return dishRepository.findActiveByRestaurant(idRestaurante, idCategoria, page, size);
    }


}
