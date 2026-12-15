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
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class AssignOrderUseCase {

    private final OrderRepository orderRepository;
    private final EmployeeRestaurantRepository employeeRestaurantRepository;


    public Order execute(Long idPedido, Long idEmpleado) {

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


        if (!orderRepository.updateIfStatus(assigned, order.getEstado())) {
            throw new InvalidOrderStatusException(ErrorMessages.ORDER_STATUS_CHANGED);
        }


        return assigned;

    }

}
