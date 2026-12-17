package com.pragma.plazoleta.model.order;

import com.pragma.plazoleta.model.constants.ErrorMessages;
import com.pragma.plazoleta.model.exception.BusinessException;
import com.pragma.plazoleta.model.exception.InvalidOrderStatusException;
import com.pragma.plazoleta.model.validation.DomainValidator;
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
    private String pin;


    public void validate() {
        DomainValidator.requireNotNull(idRestaurante, ErrorMessages.RESTAURANT_REQUIRED);

        if (platos == null || platos.isEmpty()) {
            throw new BusinessException(ErrorMessages.DISHES_REQUIRED);
        }

        platos.forEach(OrderDish::validate);
    }


    public List<Long> dishIds() {
        return platos.stream().map(OrderDish::getIdPlato).distinct().toList();
    }


    public Order changeStatus(OrderStatus nuevo) {

        if (!estado.canChangeTo(nuevo)) {
            throw new InvalidOrderStatusException(ErrorMessages.INVALID_STATUS_CHANGE.formatted(estado, nuevo));
        }

        return toBuilder().estado(nuevo).build();
    }

}
