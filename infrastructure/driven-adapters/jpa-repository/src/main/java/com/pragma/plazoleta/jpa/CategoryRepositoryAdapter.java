package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.CategoryData;
import com.pragma.plazoleta.jpa.helper.AdapterOperations;
import com.pragma.plazoleta.model.category.Category;
import com.pragma.plazoleta.model.category.gateways.CategoryRepository;
import org.reactivecommons.utils.ObjectMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public class CategoryRepositoryAdapter extends AdapterOperations<Category, CategoryData, Long, CategoryDataRepository> implements CategoryRepository {

    public CategoryRepositoryAdapter(CategoryDataRepository repository, ObjectMapper mapper) {
        super(repository, mapper, d -> mapper.map(d, Category.class));
    }

}

