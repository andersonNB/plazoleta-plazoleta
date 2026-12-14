package com.pragma.plazoleta.usecase.listrestaurants;

import com.pragma.plazoleta.model.commons.PageResult;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ListRestaurantsUseCase {

    private final RestaurantRepository restaurantRepository;

    public PageResult<Restaurant> execute(int page, int size) {
        PageResult.validate(page, size);

        return restaurantRepository.findPage(page, size);
    }

}
