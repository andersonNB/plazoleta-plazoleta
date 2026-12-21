package com.pragma.plazoleta.consumer;

import com.pragma.plazoleta.model.exception.TraceabilityServiceUnavailableException;
import com.pragma.plazoleta.model.order.OrderStatus;
import com.pragma.plazoleta.model.traceability.Traceability;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// HU-17: llamada real por HTTP a un "Trazabilidad falso". Si falla, el pedido no se detiene.
@SpringBootTest(classes = TraceabilityRestConsumerSpringTest.Config.class, webEnvironment = SpringBootTest.WebEnvironment.NONE)
class TraceabilityRestConsumerSpringTest {

    @Configuration
    @EnableAutoConfiguration
    @Import(TraceabilityRestConsumer.class)
    static class Config {
    }

    private static final MockWebServer SERVER = new MockWebServer();

    @Autowired
    private TraceabilityRestConsumer consumer;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("adapter.trazabilidad.url", () -> "http://localhost:" + SERVER.getPort());
    }

    @AfterAll
    static void tearDown() throws IOException {
        SERVER.shutdown();
    }

    @AfterEach
    void clearRequest() {
        RequestContextHolder.resetRequestAttributes();
    }

    private Traceability log(OrderStatus anterior, OrderStatus nuevo) {
        return Traceability.builder().idPedido(1L).idCliente(9L).correoCliente("cliente@correo.com")
                .estadoAnterior(anterior).estadoNuevo(nuevo).idEmpleado(20L).correoEmpleado("empleado@correo.com")
                .idRestaurante(5L).build();
    }

    @Test
    void shouldPostLogWithTheCallerToken() throws InterruptedException {
        MockHttpServletRequest incoming = new MockHttpServletRequest();
        incoming.addHeader(HttpHeaders.AUTHORIZATION, "Bearer token-de-prueba");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(incoming));
        SERVER.enqueue(new MockResponse().setResponseCode(201));

        consumer.register(log(OrderStatus.PENDIENTE, OrderStatus.EN_PREPARACION));

        RecordedRequest request = SERVER.takeRequest();
        assertEquals("POST", request.getMethod());
        assertEquals("/api/trazabilidad", request.getPath());
        assertEquals("Bearer token-de-prueba", request.getHeader(HttpHeaders.AUTHORIZATION));
        assertEquals("{\"idPedido\":1,\"idCliente\":9,\"correoCliente\":\"cliente@correo.com\","
                + "\"estadoAnterior\":\"PENDIENTE\",\"estadoNuevo\":\"EN_PREPARACION\",\"idEmpleado\":20,"
                + "\"correoEmpleado\":\"empleado@correo.com\",\"idRestaurante\":5}", request.getBody().readUtf8());
    }

    @Test
    void shouldSendNullPreviousStatusForNewOrder() throws InterruptedException {
        SERVER.enqueue(new MockResponse().setResponseCode(201));

        consumer.register(log(null, OrderStatus.PENDIENTE));

        String body = SERVER.takeRequest().getBody().readUtf8();
        assertEquals(true, body.contains("\"estadoAnterior\":null"), body);
    }

    @Test
    void shouldNotFailWhenTraceabilityIsDown() throws InterruptedException {
        SERVER.enqueue(new MockResponse().setResponseCode(503));

        assertDoesNotThrow(() -> consumer.register(log(OrderStatus.LISTO, OrderStatus.ENTREGADO)));
        SERVER.takeRequest();
    }

    @Test
    void shouldReadRestaurantLogsWithTheOwnerToken() throws InterruptedException {
        MockHttpServletRequest incoming = new MockHttpServletRequest();
        incoming.addHeader(HttpHeaders.AUTHORIZATION, "Bearer token-propietario");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(incoming));
        SERVER.enqueue(new MockResponse().setResponseCode(200).setHeader("Content-Type", "application/json").setBody("""
                [{"id":"2026-12-20T12:00:00#a","idPedido":1,"idCliente":9,"correoCliente":"cliente@correo.com",
                  "fecha":"2026-12-20T12:00:00","estadoAnterior":null,"estadoNuevo":"PENDIENTE","idEmpleado":null,
                  "correoEmpleado":null,"idRestaurante":5},
                 {"id":"2026-12-20T12:30:00#b","idPedido":1,"idCliente":9,"correoCliente":"cliente@correo.com",
                  "fecha":"2026-12-20T12:30:00","estadoAnterior":"LISTO","estadoNuevo":"ENTREGADO","idEmpleado":20,
                  "correoEmpleado":"empleado@correo.com","idRestaurante":5}]
                """));

        List<Traceability> logs = consumer.findByRestaurant(5L);

        RecordedRequest request = SERVER.takeRequest();
        assertEquals("GET", request.getMethod());
        assertEquals("/api/trazabilidad/restaurante/5", request.getPath());
        assertEquals("Bearer token-propietario", request.getHeader(HttpHeaders.AUTHORIZATION));
        assertEquals(2, logs.size());
        assertNull(logs.get(0).getEstadoAnterior());
        assertEquals(OrderStatus.PENDIENTE, logs.get(0).getEstadoNuevo());
        assertEquals(OrderStatus.LISTO, logs.get(1).getEstadoAnterior());
        assertEquals(LocalDateTime.of(2026, 12, 20, 12, 30), logs.get(1).getFecha());
        assertEquals(20L, logs.get(1).getIdEmpleado());
        assertEquals(5L, logs.get(1).getIdRestaurante());
        assertEquals("cliente@correo.com", logs.get(1).getCorreoCliente());
        assertEquals(9L, logs.get(1).getIdCliente());
        assertEquals("empleado@correo.com", logs.get(1).getCorreoEmpleado());
    }

    @Test
    void shouldReturnEmptyListWhenResponseHasNoBody() throws InterruptedException {
        SERVER.enqueue(new MockResponse().setResponseCode(200));

        assertTrue(consumer.findByRestaurant(5L).isEmpty());
        SERVER.takeRequest();
    }

    @Test
    void shouldFailClearlyWhenTraceabilityIsDownForTheReport() throws InterruptedException {
        SERVER.enqueue(new MockResponse().setResponseCode(503));

        TraceabilityServiceUnavailableException ex = assertThrows(TraceabilityServiceUnavailableException.class,
                () -> consumer.findByRestaurant(5L));

        assertEquals("No se pudo consultar la trazabilidad, intenta de nuevo", ex.getMessage());
        SERVER.takeRequest();
    }
}
