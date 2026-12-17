package com.pragma.plazoleta.usecase.markorderready;

import com.pragma.plazoleta.model.exception.ForbiddenException;
import com.pragma.plazoleta.model.exception.InvalidOrderStatusException;
import com.pragma.plazoleta.model.exception.MessagingServiceUnavailableException;
import com.pragma.plazoleta.model.exception.NotFoundException;
import com.pragma.plazoleta.model.exception.UserServiceUnavailableException;
import com.pragma.plazoleta.model.notification.gateways.NotificationGateway;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.OrderStatus;
import com.pragma.plazoleta.model.order.gateways.OrderRepository;
import com.pragma.plazoleta.model.user.User;
import com.pragma.plazoleta.model.user.gateways.UserGateway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

// HU-14: solo el empleado asignado marca LISTO; el cliente recibe por SMS el mismo PIN que se guardó.
@ExtendWith(MockitoExtension.class)
class MarkOrderReadyUseCaseTest {

    private static final Long EMPLOYEE = 20L;
    private static final Long CLIENT = 9L;
    private static final String PHONE = "+573001112233";

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private UserGateway userGateway;
    @Mock
    private NotificationGateway notificationGateway;

    @InjectMocks
    private MarkOrderReadyUseCase useCase;

    private void orderIs(OrderStatus estado, Long idChef) {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(Order.builder().id(1L).idCliente(CLIENT)
                .idRestaurante(5L).estado(estado).idChef(idChef).platos(List.of()).build()));
    }

    private void clientExists() {
        when(userGateway.findById(CLIENT)).thenReturn(Optional.of(User.builder().id(CLIENT).celular(PHONE).build()));
    }

    private void updateReturns(boolean updated) {
        when(orderRepository.updateIfStatus(any(Order.class), eq(OrderStatus.EN_PREPARACION))).thenReturn(updated);
    }

    @Test
    void shouldSaveReadyOrderAndSendTheSamePinToTheClient() {
        orderIs(OrderStatus.EN_PREPARACION, EMPLOYEE);
        clientExists();
        updateReturns(true);

        Order ready = useCase.execute(1L, EMPLOYEE);

        ArgumentCaptor<Order> saved = ArgumentCaptor.forClass(Order.class);
        ArgumentCaptor<String> message = ArgumentCaptor.forClass(String.class);
        InOrder order = inOrder(orderRepository, notificationGateway);
        order.verify(orderRepository).updateIfStatus(saved.capture(), eq(OrderStatus.EN_PREPARACION));
        order.verify(notificationGateway).sendSms(eq(PHONE), message.capture());

        String pin = saved.getValue().getPin();
        assertTrue(pin.matches("\\d{6}"), pin);
        assertEquals("Tu pedido 1 está listo. Reclámalo con el PIN " + pin, message.getValue());
        assertEquals(OrderStatus.LISTO, saved.getValue().getEstado());
        assertEquals(EMPLOYEE, saved.getValue().getIdChef());
        assertEquals(OrderStatus.LISTO, ready.getEstado());
    }

    @Test
    void shouldRestoreTheOrderWhenSmsFails() {
        orderIs(OrderStatus.EN_PREPARACION, EMPLOYEE);
        clientExists();
        updateReturns(true);
        doThrow(new MessagingServiceUnavailableException("sin servicio")).when(notificationGateway).sendSms(anyString(), anyString());

        assertThrows(MessagingServiceUnavailableException.class, () -> useCase.execute(1L, EMPLOYEE));

        ArgumentCaptor<Order> restored = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).updateIfStatus(restored.capture(), eq(OrderStatus.LISTO));
        assertEquals(OrderStatus.EN_PREPARACION, restored.getValue().getEstado());
        assertEquals(EMPLOYEE, restored.getValue().getIdChef());
        assertNull(restored.getValue().getPin());
    }

    @Test
    void shouldRejectOrderAssignedToAnotherEmployee() {
        orderIs(OrderStatus.EN_PREPARACION, 21L);

        ForbiddenException ex = assertThrows(ForbiddenException.class, () -> useCase.execute(1L, EMPLOYEE));

        assertEquals("El pedido no está asignado a ti", ex.getMessage());
        verifyNothingChanged();
    }

    @Test
    void shouldRejectOrderWithoutAssignedEmployee() {
        orderIs(OrderStatus.PENDIENTE, null);

        assertThrows(ForbiddenException.class, () -> useCase.execute(1L, EMPLOYEE));
        verifyNothingChanged();
    }

    @ParameterizedTest
    @EnumSource(value = OrderStatus.class, mode = EnumSource.Mode.EXCLUDE, names = "EN_PREPARACION")
    void shouldRejectOrderThatIsNotInPreparation(OrderStatus estado) {
        orderIs(estado, EMPLOYEE);

        assertThrows(InvalidOrderStatusException.class, () -> useCase.execute(1L, EMPLOYEE));
        verifyNothingChanged();
    }

    @Test
    void shouldNotSendSmsWhenStatusChangedMeanwhile() {
        orderIs(OrderStatus.EN_PREPARACION, EMPLOYEE);
        clientExists();
        updateReturns(false);

        assertThrows(InvalidOrderStatusException.class, () -> useCase.execute(1L, EMPLOYEE));

        verify(orderRepository, times(1)).updateIfStatus(any(), any());
        verifyNoInteractions(notificationGateway);
    }

    @Test
    void shouldNotChangeOrderWhenUsersServiceIsDown() {
        orderIs(OrderStatus.EN_PREPARACION, EMPLOYEE);
        when(userGateway.findById(CLIENT)).thenThrow(new UserServiceUnavailableException("caido"));

        assertThrows(UserServiceUnavailableException.class, () -> useCase.execute(1L, EMPLOYEE));
        verifyNothingChanged();
    }

    @Test
    void shouldNotChangeOrderWhenClientDoesNotExist() {
        orderIs(OrderStatus.EN_PREPARACION, EMPLOYEE);
        when(userGateway.findById(CLIENT)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> useCase.execute(1L, EMPLOYEE));

        assertEquals("El cliente del pedido no existe", ex.getMessage());
        verifyNothingChanged();
    }

    @Test
    void shouldReturnNotFoundWhenOrderDoesNotExist() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> useCase.execute(1L, EMPLOYEE));
        verifyNothingChanged();
    }

    private void verifyNothingChanged() {
        verify(orderRepository, never()).updateIfStatus(any(), any());
        verifyNoInteractions(notificationGateway);
    }
}
