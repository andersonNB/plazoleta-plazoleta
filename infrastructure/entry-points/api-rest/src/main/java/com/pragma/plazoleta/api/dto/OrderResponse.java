package com.pragma.plazoleta.api.dto;

import com.pragma.plazoleta.model.order.Order;

import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        Long idCliente,
        Long idRestaurante,
        String estado,
        LocalDateTime fecha,
        Long idChef,
        List<OrderDishResponse> platos
) {

    public record OrderDishResponse(Long idPlato, Integer cantidad) {
    }


    public static OrderResponse from(Order order) {

        List<OrderDishResponse> dishes = order.getPlatos().stream()
                .map(dish -> new OrderDishResponse(dish.getIdPlato(), dish.getCantidad()))
                .toList();


        return new OrderResponse(order.getId(),
                order.getIdCliente(),
                order.getIdRestaurante(),
                order.getEstado().name(),
                order.getFecha(),
                order.getIdChef(),
                dishes
        );
    }

}
