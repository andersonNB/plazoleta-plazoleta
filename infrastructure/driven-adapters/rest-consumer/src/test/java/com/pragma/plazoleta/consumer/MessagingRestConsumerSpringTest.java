package com.pragma.plazoleta.consumer;

import com.pragma.plazoleta.model.exception.MessagingServiceUnavailableException;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// HU-14: llamada real por HTTP a un "Mensajería falso". Levanta Spring para que actúe el @CircuitBreaker.
@SpringBootTest(classes = MessagingRestConsumerSpringTest.Config.class, webEnvironment = SpringBootTest.WebEnvironment.NONE)
class MessagingRestConsumerSpringTest {

    @Configuration
    @EnableAutoConfiguration
    @Import(MessagingRestConsumer.class)
    static class Config {
    }

    private static final MockWebServer SERVER = new MockWebServer();

    @Autowired
    private MessagingRestConsumer consumer;

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("adapter.mensajeria.url", () -> "http://localhost:" + SERVER.getPort());
    }

    @AfterAll
    static void tearDown() throws IOException {
        SERVER.shutdown();
    }

    @AfterEach
    void clearRequest() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void shouldPostSmsWithTheEmployeeToken() throws InterruptedException {
        MockHttpServletRequest incoming = new MockHttpServletRequest();
        incoming.addHeader(HttpHeaders.AUTHORIZATION, "Bearer token-de-prueba");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(incoming));
        SERVER.enqueue(new MockResponse().setResponseCode(202));

        consumer.sendSms("+573001112233", "Tu pedido 1 está listo");

        RecordedRequest request = SERVER.takeRequest();
        assertEquals("POST", request.getMethod());
        assertEquals("/api/sms", request.getPath());
        assertEquals("Bearer token-de-prueba", request.getHeader(HttpHeaders.AUTHORIZATION));
        assertTrue(request.getHeader(HttpHeaders.CONTENT_TYPE).startsWith("application/json"));
        assertEquals("{\"telefono\":\"+573001112233\",\"mensaje\":\"Tu pedido 1 está listo\"}", request.getBody().readUtf8());
    }

    @Test
    void shouldUseFallbackWhenMessagingFails() throws InterruptedException {
        SERVER.enqueue(new MockResponse().setResponseCode(503));

        MessagingServiceUnavailableException ex = assertThrows(MessagingServiceUnavailableException.class,
                () -> consumer.sendSms("+573001112233", "hola"));

        assertEquals("No se pudo avisar al cliente, intenta de nuevo", ex.getMessage());
        SERVER.takeRequest();
    }
}
