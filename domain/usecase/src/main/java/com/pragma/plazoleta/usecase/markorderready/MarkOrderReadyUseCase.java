package com.pragma.plazoleta.usecase.markorderready;

import com.pragma.plazoleta.model.constants.ErrorMessages;
import com.pragma.plazoleta.model.constants.NotificationMessages;
import com.pragma.plazoleta.model.exception.ForbiddenException;
import com.pragma.plazoleta.model.exception.InvalidOrderStatusException;
import com.pragma.plazoleta.model.exception.MessagingServiceUnavailableException;
import com.pragma.plazoleta.model.exception.NotFoundException;
import com.pragma.plazoleta.model.notification.gateways.NotificationGateway;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.OrderStatus;
import com.pragma.plazoleta.model.order.gateways.OrderRepository;
import com.pragma.plazoleta.model.traceability.Traceability;
import com.pragma.plazoleta.model.traceability.gateways.TraceabilityGateway;
import com.pragma.plazoleta.model.user.User;
import com.pragma.plazoleta.model.user.gateways.UserGateway;
import lombok.RequiredArgsConstructor;

import java.security.SecureRandom;

@RequiredArgsConstructor
public class MarkOrderReadyUseCase {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int PIN_LIMIT = 1_000_000;
    private static final String PIN_FORMAT = "%06d";

    private final OrderRepository orderRepository;
    private final UserGateway userGateway;
    private final NotificationGateway notificationGateway;
    private final TraceabilityGateway traceabilityGateway;


    public Order execute(Long idPedido, Long idEmpleado, String correoEmpleado) {

        Order order = orderRepository.findById(idPedido).orElseThrow(() -> new NotFoundException(ErrorMessages.ORDER_NOT_FOUND));

        if (!idEmpleado.equals(order.getIdChef())) {
            throw new ForbiddenException(ErrorMessages.ORDER_NOT_ASSIGNED_TO_YOU);
        }

        Order ready = order.changeStatus(OrderStatus.LISTO)
                .toBuilder().pin(generatePin()).build();

        User client = userGateway.findById(order.getIdCliente())
                .orElseThrow(() -> new NotFoundException(ErrorMessages.CLIENT_NOT_FOUND));

        if (!orderRepository.updateIfStatus(ready, order.getEstado())) {
            throw new InvalidOrderStatusException(ErrorMessages.ORDER_STATUS_CHANGED);
        }

        notifyClient(order, ready, client.getCelular());

        traceabilityGateway.register(Traceability.of(ready, order.getEstado(), client.getCorreo(), idEmpleado, correoEmpleado));

        return ready;
    }

    private void notifyClient(Order previous, Order ready, String celular) {

        try {
            notificationGateway.sendSms(celular, NotificationMessages.ORDER_READY.formatted(ready.getId(), ready.getPin()));
        } catch (MessagingServiceUnavailableException e) {
            orderRepository.updateIfStatus(previous, ready.getEstado());
            throw e;
        }

    }


    private String generatePin() {
        return PIN_FORMAT.formatted(RANDOM.nextInt(PIN_LIMIT));
    }

}
