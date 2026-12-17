package com.pragma.plazoleta.model.order;

import com.pragma.plazoleta.model.exception.InvalidOrderStatusException;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.EnumSource;
import com.pragma.plazoleta.model.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Reglas propias del pedido (HU-11).
class OrderTest {

    private Order order(Long idPlato, Integer cantidad) {
        return Order.builder().idRestaurante(5L)
                .platos(List.of(OrderDish.builder().idPlato(idPlato).cantidad(cantidad).build())).build();
    }

    private void expectError(Order order, String message) {
        assertEquals(message, assertThrows(BusinessException.class, order::validate).getMessage());
    }

    @Test
    void shouldAcceptValidOrder() {
        assertDoesNotThrow(() -> order(10L, 1).validate());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {0, -1})
    void shouldRejectNotPositiveQuantity(Integer quantity) {
        expectError(order(10L, quantity), "La cantidad debe ser mayor que 0");
    }

    @Test
    void shouldRejectMissingData() {
        expectError(order(null, 1), "El id del plato es obligatorio");
        expectError(order(10L, 1).toBuilder().idRestaurante(null).build(), "El restaurante es obligatorio");
        expectError(order(10L, 1).toBuilder().platos(null).build(), "El pedido debe tener al menos un plato");
        expectError(order(10L, 1).toBuilder().platos(List.of()).build(), "El pedido debe tener al menos un plato");
    }

    // HU-15: el orden de las validaciones fija el mensaje que recibe el empleado.
    private static Order readyOrder(OrderStatus estado) {
        return Order.builder().id(1L).estado(estado).pin("012345").platos(List.of()).build();
    }

    @Test
    void shouldDeliverWithCorrectPin() {
        Order original = readyOrder(OrderStatus.LISTO);

        Order delivered = original.deliver("012345");

        assertEquals(OrderStatus.ENTREGADO, delivered.getEstado());
        assertEquals(OrderStatus.LISTO, original.getEstado());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void shouldRequirePin(String pin) {
        BusinessException ex = assertThrows(BusinessException.class, () -> readyOrder(OrderStatus.LISTO).deliver(pin));

        assertEquals("El PIN es obligatorio", ex.getMessage());
    }

    @Test
    void shouldRejectWrongPin() {
        BusinessException ex = assertThrows(BusinessException.class, () -> readyOrder(OrderStatus.LISTO).deliver("012346"));

        assertEquals("El PIN no es correcto", ex.getMessage());
    }

    @ParameterizedTest
    @EnumSource(value = OrderStatus.class, mode = EnumSource.Mode.EXCLUDE, names = "LISTO")
    void shouldCheckStatusBeforePin(OrderStatus estado) {
        Order order = readyOrder(estado);

        assertThrows(InvalidOrderStatusException.class, () -> order.deliver("000000"));
    }

    // HU-16: solo PENDIENTE se cancela, y el original no cambia.
    @Test
    void shouldCancelPendingOrder() {
        Order original = readyOrder(OrderStatus.PENDIENTE);

        Order cancelled = original.cancel();

        assertEquals(OrderStatus.CANCELADO, cancelled.getEstado());
        assertEquals(OrderStatus.PENDIENTE, original.getEstado());
    }

    @ParameterizedTest
    @EnumSource(value = OrderStatus.class, mode = EnumSource.Mode.EXCLUDE, names = "PENDIENTE")
    void shouldNotCancelOrderThatIsNotPending(OrderStatus estado) {
        Order order = readyOrder(estado);

        InvalidOrderStatusException ex = assertThrows(InvalidOrderStatusException.class, order::cancel);

        assertEquals("Lo sentimos, tu pedido ya está en preparación y no puede cancelarse", ex.getMessage());
    }

}
