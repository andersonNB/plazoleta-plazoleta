package com.pragma.plazoleta.usecase.createorder;

import com.pragma.plazoleta.model.traceability.Traceability;
import com.pragma.plazoleta.model.traceability.gateways.TraceabilityGateway;
import static org.mockito.Mockito.verifyNoInteractions;
import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.model.exception.BusinessException;
import com.pragma.plazoleta.model.exception.NotFoundException;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.OrderDish;
import com.pragma.plazoleta.model.order.OrderStatus;
import com.pragma.plazoleta.model.order.gateways.OrderRepository;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

// HU-11: platos del mismo restaurante y habilitados, cantidades > 0, un solo pedido en proceso,
// estado inicial PENDIENTE y cliente tomado del token (parámetro), no del body.
@ExtendWith(MockitoExtension.class)
class CreateOrderUseCaseTest {

    private static final Long CLIENT = 9L;
    private static final String CLIENT_EMAIL = "cliente@correo.com";
    private static final Long RESTAURANT = 5L;

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private DishRepository dishRepository;
    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private TraceabilityGateway traceabilityGateway;

    @InjectMocks
    private CreateOrderUseCase useCase;

    private Order order(OrderDish... dishes) {
        return Order.builder().idRestaurante(RESTAURANT).idCliente(999L).platos(List.of(dishes)).build();
    }

    private Order validOrder() {
        return order(item(10L, 2), item(11L, 1));
    }

    private OrderDish item(Long idPlato, Integer cantidad) {
        return OrderDish.builder().idPlato(idPlato).cantidad(cantidad).build();
    }

    private Dish dish(long id, long restaurante, boolean activo) {
        return Dish.builder().id(id).nombre("Plato " + id).idRestaurante(restaurante).activo(activo).build();
    }

    private void restaurantExistsAndNoOrderInProgress() {
        when(restaurantRepository.findById(RESTAURANT)).thenReturn(Optional.of(Restaurant.builder().id(RESTAURANT).build()));
        when(orderRepository.existsByClientAndStatusIn(CLIENT, OrderStatus.inProgress())).thenReturn(false);
    }

    @Test
    void shouldSaveOrderAsPendingWithDateAndClientFromToken() {
        restaurantExistsAndNoOrderInProgress();
        when(dishRepository.findAllByIds(List.of(10L, 11L))).thenReturn(List.of(dish(10, 5, true), dish(11, 5, true)));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> ((Order) inv.getArgument(0)).toBuilder().id(1L).build());

        Order saved = useCase.execute(validOrder(), CLIENT, CLIENT_EMAIL);

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(captor.capture());
        Order sent = captor.getValue();
        assertEquals(OrderStatus.PENDIENTE, sent.getEstado());
        assertNotNull(sent.getFecha());
        assertEquals(CLIENT, sent.getIdCliente());   // no el 999 del body
        assertNull(sent.getIdChef());
        assertEquals(2, sent.getPlatos().size());
        assertEquals(1L, saved.getId());

        Traceability log = registeredLog();
        assertEquals(1L, log.getIdPedido());
        assertEquals(CLIENT, log.getIdCliente());
        assertEquals(CLIENT_EMAIL, log.getCorreoCliente());
        assertNull(log.getEstadoAnterior());
        assertEquals(OrderStatus.PENDIENTE, log.getEstadoNuevo());
        assertNull(log.getIdEmpleado());
        assertEquals(RESTAURANT, log.getIdRestaurante());
    }

    @Test
    void shouldQueryEachDishOnlyOnceWhenRepeated() {
        restaurantExistsAndNoOrderInProgress();
        when(dishRepository.findAllByIds(List.of(10L))).thenReturn(List.of(dish(10, 5, true)));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        useCase.execute(order(item(10L, 1), item(10L, 2)), CLIENT, CLIENT_EMAIL);

        verify(dishRepository).findAllByIds(List.of(10L));
    }

    @Test
    void shouldRejectQuantityZeroOrNull() {
        BusinessException zero = assertThrows(BusinessException.class, () -> useCase.execute(order(item(10L, 0)), CLIENT, CLIENT_EMAIL));
        assertThrows(BusinessException.class, () -> useCase.execute(order(item(10L, null)), CLIENT, CLIENT_EMAIL));

        assertEquals("La cantidad debe ser mayor que 0", zero.getMessage());
        verifyNoInteractions(restaurantRepository, orderRepository, dishRepository);
    }

    @Test
    void shouldRejectOrderWithoutDishes() {
        assertThrows(BusinessException.class, () -> useCase.execute(order(), CLIENT, CLIENT_EMAIL));
        Order nullDishes = Order.builder().idRestaurante(RESTAURANT).build();
        assertThrows(BusinessException.class, () -> useCase.execute(nullDishes, CLIENT, CLIENT_EMAIL));

        verifyNoInteractions(orderRepository);
    }

    @Test
    void shouldReturnNotFoundWhenRestaurantDoesNotExist() {
        when(restaurantRepository.findById(RESTAURANT)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> useCase.execute(validOrder(), CLIENT, CLIENT_EMAIL));

        assertEquals("El restaurante no existe", ex.getMessage());
        verifyNoInteractions(orderRepository, dishRepository);
    }

    @Test
    void shouldRejectWhenClientHasOrderInProgress() {
        when(restaurantRepository.findById(RESTAURANT)).thenReturn(Optional.of(Restaurant.builder().id(RESTAURANT).build()));
        when(orderRepository.existsByClientAndStatusIn(CLIENT, OrderStatus.inProgress())).thenReturn(true);

        BusinessException ex = assertThrows(BusinessException.class, () -> useCase.execute(validOrder(), CLIENT, CLIENT_EMAIL));

        assertEquals("Ya tienes un pedido en proceso", ex.getMessage());
        verifyNoInteractions(dishRepository);
        verify(orderRepository, never()).save(any());
    }

    @Test
    void inProgressStatusesShouldNotIncludeDeliveredOrCancelled() {
        // Un cliente con pedido ENTREGADO o CANCELADO sí puede volver a pedir.
        assertEquals(List.of(OrderStatus.PENDIENTE, OrderStatus.EN_PREPARACION, OrderStatus.LISTO), OrderStatus.inProgress());
    }

    @Test
    void shouldReturnNotFoundWhenADishDoesNotExist() {
        restaurantExistsAndNoOrderInProgress();
        when(dishRepository.findAllByIds(List.of(10L, 11L))).thenReturn(List.of(dish(10, 5, true)));

        NotFoundException ex = assertThrows(NotFoundException.class, () -> useCase.execute(validOrder(), CLIENT, CLIENT_EMAIL));

        assertEquals("Uno o más platos no existen", ex.getMessage());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldRejectDishFromAnotherRestaurant() {
        restaurantExistsAndNoOrderInProgress();
        when(dishRepository.findAllByIds(List.of(10L, 11L))).thenReturn(List.of(dish(10, 5, true), dish(11, 6, true)));

        BusinessException ex = assertThrows(BusinessException.class, () -> useCase.execute(validOrder(), CLIENT, CLIENT_EMAIL));

        assertEquals("Todos los platos deben ser del restaurante del pedido", ex.getMessage());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldRejectDisabledDish() {
        restaurantExistsAndNoOrderInProgress();
        when(dishRepository.findAllByIds(List.of(10L, 11L))).thenReturn(List.of(dish(10, 5, true), dish(11, 5, false)));

        BusinessException ex = assertThrows(BusinessException.class, () -> useCase.execute(validOrder(), CLIENT, CLIENT_EMAIL));

        assertEquals("Uno o más platos no están disponibles", ex.getMessage());
        verify(orderRepository, never()).save(any());
    }

    private Traceability registeredLog() {
        ArgumentCaptor<Traceability> log = ArgumentCaptor.forClass(Traceability.class);
        verify(traceabilityGateway).register(log.capture());
        return log.getValue();
    }

    @Test
    void shouldNotRegisterTraceabilityWhenOrderIsRejected() {
        when(restaurantRepository.findById(RESTAURANT)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> useCase.execute(validOrder(), CLIENT, CLIENT_EMAIL));
        verifyNoInteractions(traceabilityGateway);
    }
}
