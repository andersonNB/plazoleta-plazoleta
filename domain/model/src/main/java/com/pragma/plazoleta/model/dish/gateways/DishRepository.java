package com.pragma.plazoleta.model.dish.gateways;

import com.pragma.plazoleta.model.commons.PageResult;
import com.pragma.plazoleta.model.dish.Dish;

import java.util.List;
import java.util.Optional;

public interface DishRepository {

    Dish save(Dish dish);

    Optional<Dish> findById(Long id);


    PageResult<Dish> findActiveByRestaurant(Long idRestaurante, Long idCategoria, int page, int size);

    List<Dish> findAllByIds(List<Long> ids);
}
