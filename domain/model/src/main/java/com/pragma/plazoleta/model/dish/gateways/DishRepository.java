package com.pragma.plazoleta.model.dish.gateways;

import com.pragma.plazoleta.model.dish.Dish;

public interface DishRepository {

    Dish save(Dish dish);

}
