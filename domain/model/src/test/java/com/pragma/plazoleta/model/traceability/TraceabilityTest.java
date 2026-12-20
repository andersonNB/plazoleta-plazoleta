package com.pragma.plazoleta.model.traceability;

import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.OrderStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

// HU-17: el registro toma del pedido el id, el cliente, el restaurante y el estado nuevo.
class TraceabilityTest {

    @Test
    void shouldBuildLogFromOrder() {
        Order order = Order.builder().id(1L).idCliente(9L).idRestaurante(5L).estado(OrderStatus.LISTO).build();

        Traceability log = Traceability.of(order, OrderStatus.EN_PREPARACION, "cliente@correo.com", 20L, "empleado@correo.com");

        assertEquals(1L, log.getIdPedido());
        assertEquals(9L, log.getIdCliente());
        assertEquals("cliente@correo.com", log.getCorreoCliente());
        assertEquals(OrderStatus.EN_PREPARACION, log.getEstadoAnterior());
        assertEquals(OrderStatus.LISTO, log.getEstadoNuevo());
        assertEquals(20L, log.getIdEmpleado());
        assertEquals("empleado@correo.com", log.getCorreoEmpleado());
        assertEquals(5L, log.getIdRestaurante());
    }
}
