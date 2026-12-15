package com.pragma.plazoleta.usecase.registeremployee;

import com.pragma.plazoleta.model.validation.DomainValidator;
import com.pragma.plazoleta.model.constants.ErrorMessages;
import com.pragma.plazoleta.model.employeerestaurant.EmployeeRestaurant;
import com.pragma.plazoleta.model.employeerestaurant.gateways.EmployeeRestaurantRepository;
import com.pragma.plazoleta.model.exception.ForbiddenException;
import com.pragma.plazoleta.model.exception.NotFoundException;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class RegisterEmployeeUseCase {

    private final EmployeeRestaurantRepository employeeRestaurantRepository;
    private final RestaurantRepository restaurantRepository;


    public EmployeeRestaurant execute(Long idRestaurante, Long idEmpleado, Long idPropietario) {

        DomainValidator.requireNotNull(idEmpleado, ErrorMessages.EMPLOYEE_REQUIRED);

        Restaurant restaurant = restaurantRepository.findById(idRestaurante).orElseThrow(() -> new NotFoundException(ErrorMessages.RESTAURANT_NOT_FOUND));

        if (!restaurant.isOwnedBy(idPropietario)) {
            throw new ForbiddenException(ErrorMessages.NOT_RESTAURANT_OWNER);
        }

        EmployeeRestaurant relation = EmployeeRestaurant.builder()
                .idEmpleado(idEmpleado)
                .idRestaurante(idRestaurante)
                .build();

        return employeeRestaurantRepository.save(relation);
    }

}
