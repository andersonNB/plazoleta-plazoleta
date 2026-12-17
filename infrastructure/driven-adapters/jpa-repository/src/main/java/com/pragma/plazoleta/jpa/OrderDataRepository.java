package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.OrderData;
import com.pragma.plazoleta.model.order.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OrderDataRepository extends CrudRepository<OrderData, Long> {


    boolean existsByIdClienteAndEstadoIn(Long idCliente, List<OrderStatus> estados);

    Page<OrderData> findByIdRestauranteAndEstado(Long idRestaurante, OrderStatus estado, Pageable pageable);

    @Modifying
    @Query("update OrderData o set o.estado = :nuevo, o.idChef=:idChef, o.pin = :pin where o.id = :id and o.estado= :actual")
    int updateIfStatus(
            @Param("id") Long id,
            @Param("actual") OrderStatus actual,
            @Param("nuevo") OrderStatus nuevo,
            @Param("idChef") Long idChef,
            @Param("pin") String pin
    );

}