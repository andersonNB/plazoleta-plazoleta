package com.pragma.plazoleta.usecase.assignorder;

import com.pragma.plazoleta.model.constants.ErrorMessages;
import com.pragma.plazoleta.model.employeerestaurant.EmployeeRestaurant;
import com.pragma.plazoleta.model.employeerestaurant.gateways.EmployeeRestaurantRepository;
import com.pragma.plazoleta.model.exception.ForbiddenException;
import com.pragma.plazoleta.model.exception.InvalidOrderStatusException;
import com.pragma.plazoleta.model.exception.NotFoundException;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.OrderStatus;
import com.pragma.plazoleta.model.order.gateways.OrderRepository;
import com.pragma.plazoleta.model.traceability.Traceability;
import com.pragma.plazoleta.model.traceability.gateways.TraceabilityGateway;
import com.pragma.plazoleta.model.user.User;
import com.pragma.plazoleta.model.user.gateways.UserGateway;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class AssignOrderUseCase {

    private final OrderRepository orderRepository;
    private final EmployeeRestaurantRepository employeeRestaurantRepository;
    private final UserGateway userGateway;
    private final TraceabilityGateway traceabilityGateway;


    public Order execute(Long idPedido, Long idEmpleado, String correoEmpleado) {

        EmployeeRestaurant relation = employeeRestaurantRepository.findByIdEmpleado(idEmpleado)
                .orElseThrow(() -> new ForbiddenException(ErrorMessages.EMPLOYEE_WITHOUT_RESTAURANT));


        Order order = orderRepository.findById(idPedido)
                .orElseThrow(() -> new NotFoundException(ErrorMessages.ORDER_NOT_FOUND));


        if (!order.getIdRestaurante().equals(relation.getIdRestaurante())) {
            throw new ForbiddenException(ErrorMessages.ORDER_FROM_OTHER_RESTAURANT);
        }


        Order assigned = order.changeStatus(OrderStatus.EN_PREPARACION)
                .toBuilder()
                .idChef(idEmpleado)
                .build();

        User client = userGateway.findById(
                        order.getIdCliente())
                .orElseThrow(
                        () -> new NotFoundException(ErrorMessages.CLIENT_NOT_FOUND)
                );

        if (!orderRepository.updateIfStatus(assigned, order.getEstado())) {
            throw new InvalidOrderStatusException(ErrorMessages.ORDER_STATUS_CHANGED);
        }

        traceabilityGateway.register(
                Traceability.of(
                        assigned,
                        order.getEstado(),
                        client.getCorreo(),
                        idEmpleado,
                        correoEmpleado
                )
        );

        return assigned;

    }

}
