package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.DishData;
import com.pragma.plazoleta.jpa.helper.AdapterOperations;
import com.pragma.plazoleta.model.commons.PageResult;
import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public class DishRepositoryAdapter extends AdapterOperations<Dish, DishData, Long, DishDataRepository> implements DishRepository {

    public DishRepositoryAdapter(DishDataRepository repository, ObjectMapper mapper) {
        super(repository, mapper, d -> mapper.map(d, Dish.class));
    }

    @Override
    public PageResult<Dish> findActiveByRestaurant(Long idRestaurante, Long idCategoria, int page, int size) {

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("nombre", "id").ascending());

        Page<DishData> result = idCategoria == null
                ? repository.findByIdRestauranteAndActivoTrue(idRestaurante, pageRequest)
                : repository.findByIdRestauranteAndIdCategoriaAndActivoTrue(idRestaurante, idCategoria, pageRequest);

        return toPageResult(result);
    }

    @Override
    public List<Dish> findAllByIds(List<Long> ids) {
        return toList(repository.findAllById(ids));
    }
}
