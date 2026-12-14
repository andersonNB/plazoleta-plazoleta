package com.pragma.plazoleta.model.restaurant.gateways;

import com.pragma.plazoleta.model.commons.PageResult;
import com.pragma.plazoleta.model.restaurant.Restaurant;

import java.util.Optional;

public interface RestaurantRepository {

    Restaurant save(Restaurant restaurant);

    Optional<Restaurant> findById(Long id);

    boolean existsByNit(String nit);


    PageResult<Restaurant> findPage(int page, int size);

}
