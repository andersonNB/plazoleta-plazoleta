package com.pragma.plazoleta.model.order;

import com.pragma.plazoleta.model.exception.InvalidOrderStatusException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Flujo del pedido (HU-13 a HU-16): a qué estados se puede pasar desde cada uno.
class OrderStatusTest {

    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED = Map.of(
            OrderStatus.PENDIENTE, EnumSet.of(OrderStatus.EN_PREPARACION, OrderStatus.CANCELADO),
            OrderStatus.EN_PREPARACION, EnumSet.of(OrderStatus.LISTO),
            OrderStatus.LISTO, EnumSet.of(OrderStatus.ENTREGADO),
            OrderStatus.ENTREGADO, EnumSet.noneOf(OrderStatus.class),
            OrderStatus.CANCELADO, EnumSet.noneOf(OrderStatus.class));

    @ParameterizedTest
    @EnumSource(OrderStatus.class)
    void shouldOnlyAllowTheChangesOfTheFlow(OrderStatus actual) {
        for (OrderStatus nuevo : OrderStatus.values()) {
            assertEquals(ALLOWED.get(actual).contains(nuevo), actual.canChangeTo(nuevo), actual + " a " + nuevo);
        }
    }

    @Test
    void changeStatusShouldReturnACopyAndKeepTheOriginal() {
        Order order = Order.builder().id(1L).idCliente(9L).estado(OrderStatus.PENDIENTE).build();

        Order changed = order.changeStatus(OrderStatus.EN_PREPARACION);

        assertEquals(OrderStatus.EN_PREPARACION, changed.getEstado());
        assertEquals(9L, changed.getIdCliente());
        assertEquals(OrderStatus.PENDIENTE, order.getEstado());
    }

    @Test
    void changeStatusShouldExplainWhyItIsRejected() {
        Order order = Order.builder().estado(OrderStatus.LISTO).build();

        InvalidOrderStatusException ex = assertThrows(InvalidOrderStatusException.class,
                () -> order.changeStatus(OrderStatus.EN_PREPARACION));

        assertEquals("No se puede pasar el pedido de LISTO a EN_PREPARACION", ex.getMessage());
    }
}
