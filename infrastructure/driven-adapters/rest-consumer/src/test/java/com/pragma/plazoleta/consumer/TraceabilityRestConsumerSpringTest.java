package com.pragma.plazoleta.consumer;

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

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
