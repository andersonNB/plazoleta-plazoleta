package com.pragma.plazoleta.usecase.registeremployee;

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
    public final RestaurantRepository restaurantRepository;


    public EmployeeRestaurant execute(Long idRestaurante, Long idEmpleado, Long idPropietario) {
        Restaurant restaurant = restaurantRepository.findById(idRestaurante).orElseThrow(() -> new NotFoundException("El restaurante no existe"));

        if (!restaurant.getIdPropietario().equals(idPropietario)) {
            throw new ForbiddenException("No eres el propietario de este restaurante");
        }

        EmployeeRestaurant relation = EmployeeRestaurant.builder()
                .idEmpleado(idEmpleado)
                .idRestaurante(idRestaurante)
                .build();

        return employeeRestaurantRepository.save(relation);
    }

}
