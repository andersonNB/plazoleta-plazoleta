package com.pragma.plazoleta.usecase.listorders;

import com.pragma.plazoleta.model.commons.PageResult;
import com.pragma.plazoleta.model.constants.ErrorMessages;
import com.pragma.plazoleta.model.employeerestaurant.EmployeeRestaurant;
import com.pragma.plazoleta.model.employeerestaurant.gateways.EmployeeRestaurantRepository;
import com.pragma.plazoleta.model.exception.ForbiddenException;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.OrderStatus;
import com.pragma.plazoleta.model.order.gateways.OrderRepository;
import com.pragma.plazoleta.model.validation.DomainValidator;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ListOrdersUseCase {

    private final OrderRepository orderRepository;
    private final EmployeeRestaurantRepository employeeRestaurantRepository;


    public PageResult<Order> execute(Long idEmpleado, OrderStatus estado, int page, int size) {


        DomainValidator.requireNotNull(estado, ErrorMessages.STATUS_REQUIRED);
        PageResult.validate(page, size);

        EmployeeRestaurant relation = employeeRestaurantRepository.findByIdEmpleado(idEmpleado)
                .orElseThrow(() -> new ForbiddenException(ErrorMessages.EMPLOYEE_WITHOUT_RESTAURANT));


        return orderRepository.findByRestaurantAndStatus(relation.getIdRestaurante(), estado, page, size);
    }

}
