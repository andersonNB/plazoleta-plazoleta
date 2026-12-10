package com.pragma.plazoleta.usecase.updatedish;

import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.model.exception.NotFoundException;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UpdateDishUseCase {

    private final DishRepository dishRepository;

    public Dish execute(Long id, Integer precio, String descripcion) {
        Dish dish = dishRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("El plato no existe"));


        Dish update = dish.toBuilder()
                .precio(precio)
                .descripcion(descripcion)
                .build();


        return dishRepository.save(update);
    }

}
