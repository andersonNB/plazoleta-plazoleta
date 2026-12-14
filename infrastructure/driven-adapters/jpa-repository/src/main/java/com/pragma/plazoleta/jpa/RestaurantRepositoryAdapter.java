package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.RestaurantData;
import com.pragma.plazoleta.jpa.helper.AdapterOperations;
import com.pragma.plazoleta.model.commons.PageResult;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

@Repository
public class RestaurantRepositoryAdapter extends AdapterOperations<Restaurant, RestaurantData, Long, RestaurantDataRepository> implements RestaurantRepository
// implements ModelRepository from domain
{

    public RestaurantRepositoryAdapter(RestaurantDataRepository repository, ObjectMapper mapper) {
        /**
         *  Could be use mapper.mapBuilder if your domain model implement builder pattern
         *  super(repository, mapper, d -> mapper.mapBuilder(d,ObjectModel.ObjectModelBuilder.class).build());
         *  Or using mapper.map with the class of the object model
         */
        super(repository, mapper, d -> mapper.map(d, Restaurant.class/* change for domain model */));
    }


    @Override
    public boolean existsByNit(String nit) {
        return repository.existsByNit(nit);
    }

    @Override
    public PageResult<Restaurant> findPage(int page, int size) {

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("nombre", "id").ascending());

        return toPageResult(repository.findAll(pageRequest));
    }
}
