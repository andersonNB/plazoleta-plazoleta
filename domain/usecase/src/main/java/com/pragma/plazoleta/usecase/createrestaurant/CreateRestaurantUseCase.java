package com.pragma.plazoleta.usecase.createrestaurant;

import com.pragma.plazoleta.model.constants.ErrorMessages;
import com.pragma.plazoleta.model.constants.RoleNames;
import com.pragma.plazoleta.model.exception.BusinessException;
import com.pragma.plazoleta.model.exception.RestaurantAlreadyExistsException;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import com.pragma.plazoleta.model.user.User;
import com.pragma.plazoleta.model.user.gateways.UserGateway;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateRestaurantUseCase {

    private final UserGateway userGateway;
    private final RestaurantRepository restaurantRepository;

    public Restaurant execute(Restaurant restaurant) {

        restaurant.validate();

        if(restaurantRepository.existsByNit(restaurant.getNit())){
            throw new RestaurantAlreadyExistsException(ErrorMessages.NIT_ALREADY_EXISTS);
        }

        User user = userGateway.findById(restaurant.getIdPropietario()).orElseThrow(() -> new BusinessException(ErrorMessages.OWNER_NOT_FOUND));

        if (!RoleNames.PROPIETARIO.equals(user.getRol())) {
            throw new BusinessException(ErrorMessages.USER_IS_NOT_OWNER);
        }

        return restaurantRepository.save(restaurant);
    }


}
