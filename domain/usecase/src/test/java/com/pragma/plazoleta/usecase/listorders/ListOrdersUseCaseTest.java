package com.pragma.plazoleta.usecase.listorders;

import com.pragma.plazoleta.model.commons.PageResult;
import com.pragma.plazoleta.model.employeerestaurant.EmployeeRestaurant;
import com.pragma.plazoleta.model.employeerestaurant.gateways.EmployeeRestaurantRepository;
import com.pragma.plazoleta.model.exception.BusinessException;
import com.pragma.plazoleta.model.exception.ForbiddenException;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.OrderStatus;
import com.pragma.plazoleta.model.order.gateways.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

// HU-12: el empleado solo ve pedidos de SU restaurante, que sale de la relación de la HU-6 y no de un parámetro.
@ExtendWith(MockitoExtension.class)
class ListOrdersUseCaseTest {

    private static final Long EMPLOYEE = 20L;

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private EmployeeRestaurantRepository employeeRestaurantRepository;

    @InjectMocks
    private ListOrdersUseCase useCase;

    @Test
    void shouldListOrdersOfTheEmployeeRestaurant() {
        PageResult<Order> page = new PageResult<>(List.of(Order.builder().id(1L).build()), 0, 10, 1, 1);
        when(employeeRestaurantRepository.findByIdEmpleado(EMPLOYEE))
                .thenReturn(Optional.of(EmployeeRestaurant.builder().idEmpleado(EMPLOYEE).idRestaurante(5L).build()));
        when(orderRepository.findByRestaurantAndStatus(5L, OrderStatus.LISTO, 0, 10)).thenReturn(page);

        assertSame(page, useCase.execute(EMPLOYEE, OrderStatus.LISTO, 0, 10));
    }

    @Test
    void shouldRejectEmployeeWithoutRestaurant() {
        when(employeeRestaurantRepository.findByIdEmpleado(EMPLOYEE)).thenReturn(Optional.empty());

        ForbiddenException ex = assertThrows(ForbiddenException.class,
                () -> useCase.execute(EMPLOYEE, OrderStatus.PENDIENTE, 0, 10));

        assertEquals("El empleado no tiene un restaurante asignado", ex.getMessage());
        verifyNoInteractions(orderRepository);
    }

    @Test
    void shouldRejectMissingStatus() {
        BusinessException ex = assertThrows(BusinessException.class, () -> useCase.execute(EMPLOYEE, null, 0, 10));

        assertEquals("El estado es obligatorio", ex.getMessage());
        verifyNoInteractions(employeeRestaurantRepository, orderRepository);
    }

    @Test
    void shouldRejectInvalidPagination() {
        assertThrows(BusinessException.class, () -> useCase.execute(EMPLOYEE, OrderStatus.PENDIENTE, -1, 10));
        assertThrows(BusinessException.class, () -> useCase.execute(EMPLOYEE, OrderStatus.PENDIENTE, 0, 0));
        verifyNoInteractions(employeeRestaurantRepository, orderRepository);
    }
}
