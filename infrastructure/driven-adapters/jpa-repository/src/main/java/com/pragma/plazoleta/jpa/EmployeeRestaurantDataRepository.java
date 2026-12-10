package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.EmployeeRestaurantData;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.QueryByExampleExecutor;

import java.util.Optional;

public interface EmployeeRestaurantDataRepository extends CrudRepository<EmployeeRestaurantData, Long>, QueryByExampleExecutor<EmployeeRestaurantData> {

    Optional<EmployeeRestaurantData> findByIdEmpleado(Long idEmpleado);

}
