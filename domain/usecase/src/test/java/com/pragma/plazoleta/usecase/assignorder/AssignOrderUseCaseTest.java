package com.pragma.plazoleta.usecase.assignorder;

import com.pragma.plazoleta.model.traceability.Traceability;
import com.pragma.plazoleta.model.traceability.gateways.TraceabilityGateway;
import static org.mockito.Mockito.verifyNoInteractions;
import com.pragma.plazoleta.model.user.User;
import com.pragma.plazoleta.model.user.gateways.UserGateway;
import com.pragma.plazoleta.model.employeerestaurant.EmployeeRestaurant;
import com.pragma.plazoleta.model.employeerestaurant.gateways.EmployeeRestaurantRepository;
import com.pragma.plazoleta.model.exception.ForbiddenException;
import com.pragma.plazoleta.model.exception.InvalidOrderStatusException;
import com.pragma.plazoleta.model.exception.NotFoundException;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.OrderDish;
import com.pragma.plazoleta.model.order.OrderStatus;
import com.pragma.plazoleta.model.order.gateways.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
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

// HU-13: solo pedidos PENDIENTE y del restaurante del empleado; uno ya asignado no se puede tomar.
@ExtendWith(MockitoExtension.class)
class AssignOrderUseCaseTest {

    private static final Long EMPLOYEE = 20L;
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
    private AssignOrderUseCase useCase;

    private void employeeWorksAt(long restaurante) {
        when(employeeRestaurantRepository.findByIdEmpleado(EMPLOYEE))
                .thenReturn(Optional.of(EmployeeRestaurant.builder().idEmpleado(EMPLOYEE).idRestaurante(restaurante).build()));
    }

    private void orderIs(OrderStatus estado) {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(Order.builder().id(1L).idCliente(9L).idRestaurante(5L)
                .estado(estado).platos(List.of(OrderDish.builder().idPlato(10L).cantidad(2).build())).build()));
    }

    @Test
    void shouldAssignEmployeeAndMoveToInPreparation() {
        employeeWorksAt(5);
        orderIs(OrderStatus.PENDIENTE);
        clientExists();
        when(orderRepository.updateIfStatus(any(Order.class), eq(OrderStatus.PENDIENTE))).thenReturn(true);

        Order assigned = useCase.execute(1L, EMPLOYEE, EMPLOYEE_EMAIL);

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).updateIfStatus(captor.capture(), eq(OrderStatus.PENDIENTE));
        assertEquals(OrderStatus.EN_PREPARACION, captor.getValue().getEstado());
        assertEquals(EMPLOYEE, captor.getValue().getIdChef());
        assertEquals(9L, assigned.getIdCliente());
        assertEquals(1, assigned.getPlatos().size());

        Traceability log = registeredLog();
        assertEquals(OrderStatus.PENDIENTE, log.getEstadoAnterior());
        assertEquals(OrderStatus.EN_PREPARACION, log.getEstadoNuevo());
        assertEquals(EMPLOYEE, log.getIdEmpleado());
        assertEquals(EMPLOYEE_EMAIL, log.getCorreoEmpleado());
        assertEquals(CLIENT_EMAIL, log.getCorreoCliente());
        assertEquals(5L, log.getIdRestaurante());
    }

    @ParameterizedTest
    @EnumSource(value = OrderStatus.class, mode = EnumSource.Mode.EXCLUDE, names = "PENDIENTE")
    void shouldRejectOrderThatIsNotPending(OrderStatus estado) {
        employeeWorksAt(5);
        orderIs(estado);

        assertThrows(InvalidOrderStatusException.class, () -> useCase.execute(1L, EMPLOYEE, EMPLOYEE_EMAIL));
        verify(orderRepository, never()).updateIfStatus(any(), any());
    }

    @Test
    void shouldRejectWhenAnotherEmployeeTookItFirst() {
        // Los dos leyeron PENDIENTE, pero el otro guardó antes: la BD no actualiza ninguna fila.
        employeeWorksAt(5);
        orderIs(OrderStatus.PENDIENTE);
        clientExists();
        when(orderRepository.updateIfStatus(any(Order.class), eq(OrderStatus.PENDIENTE))).thenReturn(false);

        InvalidOrderStatusException ex = assertThrows(InvalidOrderStatusException.class, () -> useCase.execute(1L, EMPLOYEE, EMPLOYEE_EMAIL));
        assertEquals("El pedido cambió de estado, vuelve a consultarlo", ex.getMessage());
        verifyNoInteractions(traceabilityGateway);
    }

    @Test
    void shouldRejectOrderFromAnotherRestaurant() {
        employeeWorksAt(6);
        orderIs(OrderStatus.PENDIENTE);

        ForbiddenException ex = assertThrows(ForbiddenException.class, () -> useCase.execute(1L, EMPLOYEE, EMPLOYEE_EMAIL));
        assertEquals("El pedido no es de tu restaurante", ex.getMessage());
        verify(orderRepository, never()).updateIfStatus(any(), any());
    }

    @Test
    void shouldReturnNotFoundWhenOrderDoesNotExist() {
        employeeWorksAt(5);
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> useCase.execute(1L, EMPLOYEE, EMPLOYEE_EMAIL));
        assertEquals("El pedido no existe", ex.getMessage());
    }

    @Test
    void shouldRejectEmployeeWithoutRestaurant() {
        when(employeeRestaurantRepository.findByIdEmpleado(EMPLOYEE)).thenReturn(Optional.empty());

        assertThrows(ForbiddenException.class, () -> useCase.execute(1L, EMPLOYEE, EMPLOYEE_EMAIL));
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
    void shouldNotAssignWhenClientDoesNotExist() {
        employeeWorksAt(5);
        orderIs(OrderStatus.PENDIENTE);
        when(userGateway.findById(9L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> useCase.execute(1L, EMPLOYEE, EMPLOYEE_EMAIL));
        assertEquals("El cliente del pedido no existe", ex.getMessage());
        verify(orderRepository, never()).updateIfStatus(any(), any());
        verifyNoInteractions(traceabilityGateway);
    }
}
