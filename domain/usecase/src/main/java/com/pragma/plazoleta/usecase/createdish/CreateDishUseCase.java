package com.pragma.plazoleta.usecase.createdish;

import com.pragma.plazoleta.model.constants.ErrorMessages;
import com.pragma.plazoleta.model.category.gateways.CategoryRepository;
import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.model.exception.BusinessException;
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

        if (!dish.hasValidPrice()) {
            throw new BusinessException(ErrorMessages.INVALID_PRICE);
        }

        Restaurant restaurant = restaurantRepository.findById(dish.getIdRestaurante()).orElseThrow(() -> new NotFoundException(ErrorMessages.RESTAURANT_NOT_FOUND));


        if (!restaurant.getIdPropietario().equals(idPropietario)) {
            throw new ForbiddenException(ErrorMessages.NOT_RESTAURANT_OWNER);
        }


        categoryRepository.findById(dish.getIdCategoria()).orElseThrow(() -> new NotFoundException(ErrorMessages.CATEGORY_NOT_FOUND));

        Dish newDish = dish.toBuilder().activo(true).build();

        return dishRepository.save(newDish);

    }

}
