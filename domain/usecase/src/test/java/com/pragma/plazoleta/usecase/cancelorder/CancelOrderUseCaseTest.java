package com.pragma.plazoleta.usecase.cancelorder;

import com.pragma.plazoleta.model.traceability.Traceability;
import com.pragma.plazoleta.model.traceability.gateways.TraceabilityGateway;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.junit.jupiter.api.Assertions.assertNull;
import com.pragma.plazoleta.model.exception.ForbiddenException;
import com.pragma.plazoleta.model.exception.InvalidOrderStatusException;
import com.pragma.plazoleta.model.exception.NotFoundException;
import com.pragma.plazoleta.model.order.Order;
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
import static org.mockito.Mockito.when;

// HU-16: el cliente cancela su pedido solo si sigue PENDIENTE; si no, recibe el mensaje exacto del criterio.
@ExtendWith(MockitoExtension.class)
class CancelOrderUseCaseTest {

    private static final Long CLIENT = 9L;
    private static final String CLIENT_EMAIL = "cliente@correo.com";
    private static final String CANNOT_CANCEL = "Lo sentimos, tu pedido ya está en preparación y no puede cancelarse";

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private TraceabilityGateway traceabilityGateway;

    @InjectMocks
    private CancelOrderUseCase useCase;

    private void orderIs(OrderStatus estado) {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(Order.builder().id(1L).idCliente(CLIENT)
                .idRestaurante(5L).estado(estado).platos(List.of()).build()));
    }

    @Test
    void shouldCancelPendingOrder() {
        orderIs(OrderStatus.PENDIENTE);
        when(orderRepository.updateIfStatus(any(Order.class), eq(OrderStatus.PENDIENTE))).thenReturn(true);

        Order cancelled = useCase.execute(1L, CLIENT, CLIENT_EMAIL);

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).updateIfStatus(captor.capture(), eq(OrderStatus.PENDIENTE));
        assertEquals(OrderStatus.CANCELADO, captor.getValue().getEstado());
        assertEquals(OrderStatus.CANCELADO, cancelled.getEstado());

        Traceability log = registeredLog();
        assertEquals(OrderStatus.PENDIENTE, log.getEstadoAnterior());
        assertEquals(OrderStatus.CANCELADO, log.getEstadoNuevo());
        assertEquals(CLIENT_EMAIL, log.getCorreoCliente());
        assertNull(log.getIdEmpleado());
    }

    @ParameterizedTest
    @EnumSource(value = OrderStatus.class, mode = EnumSource.Mode.EXCLUDE, names = "PENDIENTE")
    void shouldRejectOrderThatIsNotPendingWithTheExactMessage(OrderStatus estado) {
        orderIs(estado);

        InvalidOrderStatusException ex = assertThrows(InvalidOrderStatusException.class, () -> useCase.execute(1L, CLIENT, CLIENT_EMAIL));

        assertEquals(CANNOT_CANCEL, ex.getMessage());
        verify(orderRepository, never()).updateIfStatus(any(), any());
    }

    @Test
    void shouldRejectWhenEmployeeTookItMeanwhile() {
        // Se leyó PENDIENTE, pero un empleado lo asignó antes de guardar: la BD no actualiza ninguna fila.
        orderIs(OrderStatus.PENDIENTE);
        when(orderRepository.updateIfStatus(any(Order.class), eq(OrderStatus.PENDIENTE))).thenReturn(false);

        InvalidOrderStatusException ex = assertThrows(InvalidOrderStatusException.class, () -> useCase.execute(1L, CLIENT, CLIENT_EMAIL));

        assertEquals(CANNOT_CANCEL, ex.getMessage());
    }

    @Test
    void shouldRejectOrderOfAnotherClient() {
        orderIs(OrderStatus.PENDIENTE);

        ForbiddenException ex = assertThrows(ForbiddenException.class, () -> useCase.execute(1L, 99L, "otro@correo.com"));

        assertEquals("El pedido no es tuyo", ex.getMessage());
        verify(orderRepository, never()).updateIfStatus(any(), any());
    }

    @Test
    void shouldReturnNotFoundWhenOrderDoesNotExist() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> useCase.execute(1L, CLIENT, CLIENT_EMAIL));
        verify(orderRepository, never()).updateIfStatus(any(), any());
    }

    private Traceability registeredLog() {
        ArgumentCaptor<Traceability> log = ArgumentCaptor.forClass(Traceability.class);
        verify(traceabilityGateway).register(log.capture());
        return log.getValue();
    }

    @Test
    void shouldNotRegisterTraceabilityWhenCancelFails() {
        orderIs(OrderStatus.EN_PREPARACION);

        assertThrows(InvalidOrderStatusException.class, () -> useCase.execute(1L, CLIENT, CLIENT_EMAIL));
        verifyNoInteractions(traceabilityGateway);
    }
}
