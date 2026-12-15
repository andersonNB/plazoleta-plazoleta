package com.pragma.plazoleta.model.order;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class Order {

    private Long id;
    private Long idCliente;
    private LocalDateTime fecha;
    private OrderStatus estado;
    private Long idChef;
    private Long idRestaurante;
    private List<OrderDish> platos;


    public boolean hasValidDishes() {
        return platos != null && !platos.isEmpty() && platos.stream().allMatch(OrderDish::hasValidQuantity);
    }


    public List<Long> dishIds() {
        return platos.stream().map(OrderDish::getIdPlato).distinct().toList();
    }

}
