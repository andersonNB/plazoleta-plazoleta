package com.pragma.plazoleta.model.order;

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
}
