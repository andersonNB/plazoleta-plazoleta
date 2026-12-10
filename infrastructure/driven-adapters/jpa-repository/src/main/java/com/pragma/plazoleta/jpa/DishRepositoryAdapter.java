package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.DishData;
import com.pragma.plazoleta.jpa.helper.AdapterOperations;
import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;


@Repository
public class DishRepositoryAdapter extends AdapterOperations<Dish, DishData, Long, DishDataRepository> implements DishRepository {

    public DishRepositoryAdapter(DishDataRepository repository, ObjectMapper mapper) {
        super(repository, mapper, d -> mapper.map(d, Dish.class));
    }

}
