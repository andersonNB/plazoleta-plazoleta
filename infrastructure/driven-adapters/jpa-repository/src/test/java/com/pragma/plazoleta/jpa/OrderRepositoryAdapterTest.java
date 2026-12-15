package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.OrderData;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.OrderDish;
import com.pragma.plazoleta.model.order.OrderStatus;
import com.pragma.plazoleta.model.order.gateways.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// HU-11: el pedido y sus platos se guardan en UN save (cascade). Cada plato apunta a su pedido.
class OrderRepositoryAdapterTest {

    @Mock
    private OrderDataRepository repository;

    private OrderRepository gateway;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        gateway = new OrderRepositoryAdapter(repository);
    }

    @Test
    void shouldSaveOrderWithDishesLinkedToTheOrder() {
        when(repository.save(any(OrderData.class))).thenAnswer(inv -> {
            OrderData data = inv.getArgument(0);
            data.setId(1L); // la BD asigna el id
            return data;
        });
        LocalDateTime now = LocalDateTime.now();
        Order order = Order.builder().idCliente(9L).idRestaurante(5L).estado(OrderStatus.PENDIENTE).fecha(now)
                .platos(List.of(OrderDish.builder().idPlato(10L).cantidad(2).build(),
                        OrderDish.builder().idPlato(11L).cantidad(1).build()))
                .build();

        Order saved = gateway.save(order);

        ArgumentCaptor<OrderData> captor = ArgumentCaptor.forClass(OrderData.class);
        verify(repository).save(captor.capture());
        OrderData data = captor.getValue();
        assertEquals(2, data.getPlatos().size());
        assertSame(data, data.getPlatos().get(0).getPedido());   // sin esto, id_pedido quedaría null
        assertEquals(9L, data.getIdCliente());
        assertEquals(5L, data.getIdRestaurante());
        assertEquals(OrderStatus.PENDIENTE, data.getEstado());

        assertEquals(1L, saved.getId());
        assertEquals(now, saved.getFecha());
        assertEquals(9L, saved.getIdCliente());
        assertEquals(5L, saved.getIdRestaurante());
        assertEquals(OrderStatus.PENDIENTE, saved.getEstado());
        assertEquals(11L, saved.getPlatos().get(1).getIdPlato());
        assertEquals(2, saved.getPlatos().get(0).getCantidad());
    }

    @Test
    void shouldAskIfClientHasOrderInGivenStatuses() {
        when(repository.existsByIdClienteAndEstadoIn(9L, OrderStatus.inProgress())).thenReturn(true);

        assertTrue(gateway.existsByClientAndStatusIn(9L, OrderStatus.inProgress()));
    }
}
