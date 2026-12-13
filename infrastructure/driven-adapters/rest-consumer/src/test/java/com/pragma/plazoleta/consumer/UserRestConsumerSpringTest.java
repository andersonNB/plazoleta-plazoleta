package com.pragma.plazoleta.consumer;

import com.pragma.plazoleta.consumer.config.RestConsumerConfig;
import com.pragma.plazoleta.model.exception.UserServiceUnavailableException;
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
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Este test SÍ levanta Spring: @CircuitBreaker solo funciona a través del proxy que crea Spring.
// Usa el RestClient real de RestConsumerConfig contra un servidor falso.
@SpringBootTest(classes = UserRestConsumerSpringTest.Config.class, webEnvironment = SpringBootTest.WebEnvironment.NONE)
class UserRestConsumerSpringTest {

    @Configuration
    @EnableAutoConfiguration
    @Import({RestConsumerConfig.class, UserRestConsumer.class})
    static class Config {
    }

    private static final MockWebServer SERVER = new MockWebServer();

    @Autowired
    private UserRestConsumer consumer;

    // Pone la URL del servidor falso donde la app real leería adapter.restconsumer.url del yaml.
    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("adapter.restconsumer.url", () -> "http://localhost:" + SERVER.getPort());
    }

    @AfterAll
    static void tearDown() throws IOException {
        SERVER.shutdown();
    }

    @AfterEach
    void clearRequest() {
        RequestContextHolder.resetRequestAttributes();
    }

    private void enqueue(int status, String json) {
        SERVER.enqueue(new MockResponse().setResponseCode(status)
                .addHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE).setBody(json));
    }

    @Test
    void shouldForwardCallerTokenToTheOtherService() throws InterruptedException {
        // Simula la petición entrante con el token del usuario.
        MockHttpServletRequest incoming = new MockHttpServletRequest();
        incoming.addHeader(HttpHeaders.AUTHORIZATION, "Bearer token-de-prueba");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(incoming));
        enqueue(200, "{\"id\":7,\"rol\":\"PROPIETARIO\"}");

        consumer.findById(7L);

        // Sin el interceptor conectado en getRestClient, este header no viaja y el otro servicio responde 401.
        RecordedRequest request = SERVER.takeRequest();
        assertEquals("Bearer token-de-prueba", request.getHeader(HttpHeaders.AUTHORIZATION));
    }

    @Test
    void shouldNotSendAuthorizationWhenThereIsNoIncomingRequest() throws InterruptedException {
        enqueue(200, "{\"id\":7,\"rol\":\"PROPIETARIO\"}");

        consumer.findById(7L);

        assertNull(SERVER.takeRequest().getHeader(HttpHeaders.AUTHORIZATION));
    }

    @Test
    void shouldUseFallbackWhenUsersServiceFails() throws InterruptedException {
        // Usuarios falla: el fallback lo traduce a la excepción que termina en 503.
        enqueue(500, "{}");

        UserServiceUnavailableException ex = assertThrows(UserServiceUnavailableException.class, () -> consumer.findById(7L));

        assertEquals("El servicio de usuarios no está disponible", ex.getMessage());
        SERVER.takeRequest();
    }
}
