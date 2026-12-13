package com.pragma.plazoleta.usecase.updatedish;

import com.pragma.plazoleta.model.constants.ErrorMessages;
import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.model.exception.BusinessException;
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
                .orElseThrow(() -> new NotFoundException(ErrorMessages.DISH_NOT_FOUND));

        Restaurant restaurant = restaurantRepository.findById(dish.getIdRestaurante())
                .orElseThrow(() -> new NotFoundException(ErrorMessages.RESTAURANT_NOT_FOUND));


        if (!restaurant.getIdPropietario().equals(idPropietario)) {
            throw new ForbiddenException(ErrorMessages.NOT_RESTAURANT_OWNER);
        }

        Dish update = dish.toBuilder()
                .precio(precio)
                .descripcion(descripcion)
                .build();

        if (!update.hasValidPrice()) {
            throw new BusinessException(ErrorMessages.INVALID_PRICE);
        }

        return dishRepository.save(update);
    }

}
