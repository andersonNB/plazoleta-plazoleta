package com.pragma.plazoleta.api.dto;

import com.pragma.plazoleta.model.employeerestaurant.EmployeeRestaurant;

public record EmployeeRestaurantResponse(
        Long id, Long idEmpleado, Long idRestaurante
) {


    public static EmployeeRestaurantResponse from(EmployeeRestaurant relation) {
        return new EmployeeRestaurantResponse(relation.getId(), relation.getIdEmpleado(), relation.getIdRestaurante());
    }
}
