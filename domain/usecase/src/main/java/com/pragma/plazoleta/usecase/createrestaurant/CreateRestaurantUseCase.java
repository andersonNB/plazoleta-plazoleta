package com.pragma.plazoleta.usecase.createrestaurant;

import com.pragma.plazoleta.model.exception.BusinessException;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import com.pragma.plazoleta.model.user.User;
import com.pragma.plazoleta.model.user.gateways.UserGateway;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateRestaurantUseCase {

    private static final String OWNER_ROLE = "PROPIETARIO";
    private final UserGateway userGateway;
    private final RestaurantRepository restaurantRepository;

    public Restaurant execute(Restaurant restaurant) {

        User user = userGateway.findById(restaurant.getIdPropietario()).orElseThrow(() -> new BusinessException("El propietario no existe"));

        if (!OWNER_ROLE.equals(user.getRol())) {
            throw new BusinessException("El usuario no tiene rol PROPIETARIO");
        }

        return restaurantRepository.save(restaurant);
    }


}
