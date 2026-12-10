package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.DishData;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.QueryByExampleExecutor;

public interface DishDataRepository extends CrudRepository<DishData, Long>, QueryByExampleExecutor<DishData> {
}
