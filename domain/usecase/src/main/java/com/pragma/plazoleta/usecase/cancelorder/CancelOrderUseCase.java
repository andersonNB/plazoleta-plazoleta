package com.pragma.plazoleta.usecase.cancelorder;

import com.pragma.plazoleta.model.constants.ErrorMessages;
import com.pragma.plazoleta.model.exception.ForbiddenException;
import com.pragma.plazoleta.model.exception.InvalidOrderStatusException;
import com.pragma.plazoleta.model.exception.NotFoundException;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.gateways.OrderRepository;
import com.pragma.plazoleta.model.traceability.Traceability;
import com.pragma.plazoleta.model.traceability.gateways.TraceabilityGateway;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CancelOrderUseCase {


    private final OrderRepository orderRepository;
    private final TraceabilityGateway traceabilityGateway;


    public Order execute(Long idPedido, Long idCliente, String correoCliente) {

        Order order = orderRepository.findById(idPedido)
                .orElseThrow(() -> new NotFoundException(ErrorMessages.ORDER_NOT_FOUND));


        if (!idCliente.equals(order.getIdCliente())) {
            throw new ForbiddenException(ErrorMessages.ORDER_FROM_OTHER_CLIENT);
        }


        Order cancelled = order.cancel();

        if (!orderRepository.updateIfStatus(cancelled, order.getEstado())) {
            throw new InvalidOrderStatusException(ErrorMessages.ORDER_CANNOT_BE_CANCELLED);
        }

        traceabilityGateway.register(
                Traceability.of(
                        cancelled,
                        order.getEstado(),
                        correoCliente,
                        null,
                        null
                )
        );

        return cancelled;

    }


}
