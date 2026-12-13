package com.pragma.plazoleta.model.employeerestaurant.gateways;

import com.pragma.plazoleta.model.employeerestaurant.EmployeeRestaurant;

import java.util.Optional;

public interface EmployeeRestaurantRepository {

    EmployeeRestaurant save(EmployeeRestaurant employeeRestaurant);

    Optional<EmployeeRestaurant> findByIdEmpleado(Long idEmpleado);


}
