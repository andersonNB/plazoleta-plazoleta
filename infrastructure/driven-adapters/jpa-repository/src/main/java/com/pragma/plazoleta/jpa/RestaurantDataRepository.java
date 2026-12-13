package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.RestaurantData;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.QueryByExampleExecutor;

public interface RestaurantDataRepository extends CrudRepository<RestaurantData, Long>, QueryByExampleExecutor<RestaurantData> {

    boolean existsByNit(String nit);
}
