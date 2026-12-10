package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.CategoryData;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.QueryByExampleExecutor;

public interface CategoryDataRepository extends CrudRepository<CategoryData, Long>, QueryByExampleExecutor<CategoryData> {
}
