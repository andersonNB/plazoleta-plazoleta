package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.OrderData;
import com.pragma.plazoleta.model.order.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface OrderDataRepository extends CrudRepository<OrderData, Long> {


    boolean existsByIdClienteAndEstadoIn(Long idCliente, List<OrderStatus> estados);

    Page<OrderData> findByIdRestauranteAndEstado(Long idRestaurante, OrderStatus estado, Pageable pageable);

}
