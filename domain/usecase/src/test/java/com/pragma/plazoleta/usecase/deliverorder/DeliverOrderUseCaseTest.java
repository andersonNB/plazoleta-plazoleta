package com.pragma.plazoleta.usecase.deliverorder;

import com.pragma.plazoleta.model.traceability.Traceability;
import com.pragma.plazoleta.model.traceability.gateways.TraceabilityGateway;
import static org.mockito.Mockito.verifyNoInteractions;
import com.pragma.plazoleta.model.user.User;
import com.pragma.plazoleta.model.user.gateways.UserGateway;
import com.pragma.plazoleta.model.employeerestaurant.EmployeeRestaurant;
import com.pragma.plazoleta.model.employeerestaurant.gateways.EmployeeRestaurantRepository;
import com.pragma.plazoleta.model.exception.BusinessException;
import com.pragma.plazoleta.model.exception.ForbiddenException;
import com.pragma.plazoleta.model.exception.InvalidOrderStatusException;
import com.pragma.plazoleta.model.exception.NotFoundException;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.OrderStatus;
import com.pragma.plazoleta.model.order.gateways.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

// HU-15: un empleado del restaurante entrega un pedido LISTO solo con el PIN correcto.
@ExtendWith(MockitoExtension.class)
class DeliverOrderUseCaseTest {

    private static final Long EMPLOYEE = 20L;
    private static final String PIN = "012345";
    private static final String EMPLOYEE_EMAIL = "empleado@correo.com";
    private static final String CLIENT_EMAIL = "cliente@correo.com";

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private EmployeeRestaurantRepository employeeRestaurantRepository;

    @Mock
    private UserGateway userGateway;
    @Mock
    private TraceabilityGateway traceabilityGateway;

    @InjectMocks
    private DeliverOrderUseCase useCase;

    private void employeeWorksAt(long restaurante) {
        when(employeeRestaurantRepository.findByIdEmpleado(EMPLOYEE))
                .thenReturn(Optional.of(EmployeeRestaurant.builder().idEmpleado(EMPLOYEE).idRestaurante(restaurante).build()));
    }

    private void orderIs(OrderStatus estado) {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(Order.builder().id(1L).idCliente(9L).idRestaurante(5L)
                .estado(estado).idChef(21L).pin(PIN).platos(List.of()).build()));
    }

    @Test
    void shouldDeliverReadyOrderWithCorrectPin() {
        employeeWorksAt(5);
        orderIs(OrderStatus.LISTO);
        clientExists();
        when(orderRepository.updateIfStatus(any(Order.class), eq(OrderStatus.LISTO))).thenReturn(true);

        Order delivered = useCase.execute(1L, PIN, EMPLOYEE, EMPLOYEE_EMAIL);

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).updateIfStatus(captor.capture(), eq(OrderStatus.LISTO));
        assertEquals(OrderStatus.ENTREGADO, captor.getValue().getEstado());
        assertEquals(21L, captor.getValue().getIdChef());
        assertEquals(PIN, captor.getValue().getPin());
        assertEquals(OrderStatus.ENTREGADO, delivered.getEstado());

        Traceability log = registeredLog();
        assertEquals(OrderStatus.LISTO, log.getEstadoAnterior());
        assertEquals(OrderStatus.ENTREGADO, log.getEstadoNuevo());
        assertEquals(EMPLOYEE, log.getIdEmpleado());
        assertEquals(EMPLOYEE_EMAIL, log.getCorreoEmpleado());
        assertEquals(CLIENT_EMAIL, log.getCorreoCliente());
    }

    @Test
    void shouldRejectWrongPinWithoutSaving() {
        employeeWorksAt(5);
        orderIs(OrderStatus.LISTO);

        BusinessException ex = assertThrows(BusinessException.class, () -> useCase.execute(1L, "999999", EMPLOYEE, EMPLOYEE_EMAIL));

        assertEquals("El PIN no es correcto", ex.getMessage());
        verifyNoInteractions(userGateway, traceabilityGateway);
        verify(orderRepository, never()).updateIfStatus(any(), any());
    }

    @Test
    void shouldRejectDeliveredOrderEvenWithCorrectPin() {
        employeeWorksAt(5);
        orderIs(OrderStatus.ENTREGADO);

        assertThrows(InvalidOrderStatusException.class, () -> useCase.execute(1L, PIN, EMPLOYEE, EMPLOYEE_EMAIL));
        verify(orderRepository, never()).updateIfStatus(any(), any());
    }

    @Test
    void shouldRejectWhenStatusChangedMeanwhile() {
        employeeWorksAt(5);
        orderIs(OrderStatus.LISTO);
        clientExists();
        when(orderRepository.updateIfStatus(any(Order.class), eq(OrderStatus.LISTO))).thenReturn(false);

        InvalidOrderStatusException ex = assertThrows(InvalidOrderStatusException.class, () -> useCase.execute(1L, PIN, EMPLOYEE, EMPLOYEE_EMAIL));
        assertEquals("El pedido cambió de estado, vuelve a consultarlo", ex.getMessage());
        verifyNoInteractions(traceabilityGateway);
    }

    @Test
    void shouldRejectOrderFromAnotherRestaurant() {
        employeeWorksAt(6);
        orderIs(OrderStatus.LISTO);

        ForbiddenException ex = assertThrows(ForbiddenException.class, () -> useCase.execute(1L, PIN, EMPLOYEE, EMPLOYEE_EMAIL));

        assertEquals("El pedido no es de tu restaurante", ex.getMessage());
        verify(orderRepository, never()).updateIfStatus(any(), any());
    }

    @Test
    void shouldReturnNotFoundWhenOrderDoesNotExist() {
        employeeWorksAt(5);
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> useCase.execute(1L, PIN, EMPLOYEE, EMPLOYEE_EMAIL));
    }

    @Test
    void shouldRejectEmployeeWithoutRestaurant() {
        when(employeeRestaurantRepository.findByIdEmpleado(EMPLOYEE)).thenReturn(Optional.empty());

        assertThrows(ForbiddenException.class, () -> useCase.execute(1L, PIN, EMPLOYEE, EMPLOYEE_EMAIL));
        verifyNoInteractions(orderRepository);
    }

    private void clientExists() {
        when(userGateway.findById(9L)).thenReturn(Optional.of(User.builder().id(9L).correo(CLIENT_EMAIL).build()));
    }

    private Traceability registeredLog() {
        ArgumentCaptor<Traceability> log = ArgumentCaptor.forClass(Traceability.class);
        verify(traceabilityGateway).register(log.capture());
        return log.getValue();
    }

    @Test
    void shouldNotDeliverWhenClientDoesNotExist() {
        employeeWorksAt(5);
        orderIs(OrderStatus.LISTO);
        when(userGateway.findById(9L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> useCase.execute(1L, PIN, EMPLOYEE, EMPLOYEE_EMAIL));
        verify(orderRepository, never()).updateIfStatus(any(), any());
        verifyNoInteractions(traceabilityGateway);
    }
}
