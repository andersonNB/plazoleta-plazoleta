package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.EmployeeRestaurantData;
import com.pragma.plazoleta.jpa.helper.AdapterOperations;
import com.pragma.plazoleta.model.employeerestaurant.EmployeeRestaurant;
import com.pragma.plazoleta.model.employeerestaurant.gateways.EmployeeRestaurantRepository;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class EmployeeRestaurantRepositoryAdapter extends AdapterOperations<EmployeeRestaurant, EmployeeRestaurantData, Long, EmployeeRestaurantDataRepository> implements EmployeeRestaurantRepository {

    public EmployeeRestaurantRepositoryAdapter(EmployeeRestaurantDataRepository repository, ObjectMapper mapper) {
        super(repository, mapper, d -> mapper.map(d, EmployeeRestaurant.class));
    }


    @Override
    public Optional<EmployeeRestaurant> findByIdEmpleado(Long idEmpleado) {
        return repository.findByIdEmpleado(idEmpleado).map(this::toEntity);
    }
}
