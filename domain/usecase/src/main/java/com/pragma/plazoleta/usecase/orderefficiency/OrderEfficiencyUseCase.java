package com.pragma.plazoleta.usecase.orderefficiency;

import com.pragma.plazoleta.model.constants.ErrorMessages;
import com.pragma.plazoleta.model.efficiency.EfficiencyReport;
import com.pragma.plazoleta.model.exception.ForbiddenException;
import com.pragma.plazoleta.model.exception.NotFoundException;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import com.pragma.plazoleta.model.traceability.gateways.TraceabilityGateway;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class OrderEfficiencyUseCase {

    private final RestaurantRepository restaurantRepository;
    private final TraceabilityGateway traceabilityGateway;


    public EfficiencyReport execute(Long idRestaurante, Long idPropietario) {

        Restaurant restaurant = restaurantRepository.findById(idRestaurante).orElseThrow(
                () -> new NotFoundException(ErrorMessages.RESTAURANT_NOT_FOUND)
        );

        if (!restaurant.isOwnedBy(idPropietario)) {
            throw new ForbiddenException(ErrorMessages.NOT_RESTAURANT_OWNER);
        }

        return EfficiencyReport.from(traceabilityGateway.findByRestaurant(idRestaurante));

    }

}
