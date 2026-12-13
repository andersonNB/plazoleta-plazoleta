package com.pragma.plazoleta.usecase.getrestaurant;

import com.pragma.plazoleta.model.constants.ErrorMessages;
import com.pragma.plazoleta.model.exception.NotFoundException;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import lombok.RequiredArgsConstructor;
@RequiredArgsConstructor
public class GetRestaurantUseCase {

    private final RestaurantRepository restaurantRepository;

    public Restaurant execute(Long id){
        return restaurantRepository.findById(id)
                .orElseThrow(()-> new NotFoundException(ErrorMessages.RESTAURANT_NOT_FOUND));
    }

}
