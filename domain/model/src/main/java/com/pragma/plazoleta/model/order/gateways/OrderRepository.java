package com.pragma.plazoleta.model.order.gateways;

import com.pragma.plazoleta.model.commons.PageResult;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.OrderStatus;

import java.util.List;

public interface OrderRepository {

    Order save(Order order);

    boolean existsByClientAndStatusIn(Long idCliente, List<OrderStatus> estados);

    PageResult<Order> findByRestaurantAndStatus(Long idRestaurante, OrderStatus estado, int page, int size);

}
