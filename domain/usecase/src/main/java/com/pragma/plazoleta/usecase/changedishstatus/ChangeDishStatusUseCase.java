package com.pragma.plazoleta.usecase.changedishstatus;

import com.pragma.plazoleta.model.validation.DomainValidator;
import com.pragma.plazoleta.model.constants.ErrorMessages;
import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.model.exception.ForbiddenException;
import com.pragma.plazoleta.model.exception.NotFoundException;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ChangeDishStatusUseCase {

    private final DishRepository dishRepository;
    private final RestaurantRepository restaurantRepository;


    public Dish execute(Long id, Boolean activo, Long idPropietario) {

        DomainValidator.requireNotNull(activo, ErrorMessages.STATUS_REQUIRED);

        Dish dish = dishRepository.findById(id).orElseThrow(() -> new NotFoundException(ErrorMessages.DISH_NOT_FOUND));

        Restaurant restaurant = restaurantRepository.findById(dish.getIdRestaurante()).orElseThrow(() -> new NotFoundException(ErrorMessages.RESTAURANT_NOT_FOUND));


        if (!restaurant.isOwnedBy(idPropietario)) {
            throw new ForbiddenException(ErrorMessages.NOT_RESTAURANT_OWNER);
        }


        return dishRepository.save(dish.toBuilder().activo(activo).build());
    }

}
