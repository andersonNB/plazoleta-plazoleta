package com.pragma.plazoleta.model.category.gateways;

import com.pragma.plazoleta.model.category.Category;

import java.util.Optional;

public interface CategoryRepository {

    Optional<Category> findById(Long id);

}
