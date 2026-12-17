package com.pragma.plazoleta.usecase.cancelorder;

import com.pragma.plazoleta.model.constants.ErrorMessages;
import com.pragma.plazoleta.model.exception.ForbiddenException;
import com.pragma.plazoleta.model.exception.InvalidOrderStatusException;
import com.pragma.plazoleta.model.exception.NotFoundException;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.gateways.OrderRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CancelOrderUseCase {


    private final OrderRepository orderRepository;


    public Order execute(Long idPedido, Long idCliente) {

        Order order = orderRepository.findById(idPedido)
                .orElseThrow(() -> new NotFoundException(ErrorMessages.ORDER_NOT_FOUND));


        if (!idCliente.equals(order.getIdCliente())) {
            throw new ForbiddenException(ErrorMessages.ORDER_FROM_OTHER_CLIENT);
        }


        Order cancelled = order.cancel();

        if (!orderRepository.updateIfStatus(cancelled, order.getEstado())) {
            throw new InvalidOrderStatusException(ErrorMessages.ORDER_CANNOT_BE_CANCELLED);
        }

        return cancelled;

    }


}
