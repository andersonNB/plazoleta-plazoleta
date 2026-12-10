package com.pragma.plazoleta.consumer;

import com.pragma.plazoleta.model.user.User;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import com.pragma.plazoleta.consumer.config.RestConsumerConfig;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Test del adaptador HTTP: MockWebServer es un "Usuarios falso" que corre en un puerto local.
// Probamos la llamada real de RestClient (URL, método, JSON) sin levantar el microservicio de verdad.
class RestConsumerTest {

    private static MockWebServer mockWebServer;
    private static UserRestConsumer restConsumer;

    @BeforeAll
    static void setUp() throws IOException {
        // Arranca el servidor falso una vez para toda la clase.
        mockWebServer = new MockWebServer();
        mockWebServer.start();

        // Mismo RestClient que arma RestConsumerConfig, pero con la URL del servidor falso en vez de localhost:8081.
        RestClient restClient = RestClient.builder()
                .baseUrl(mockWebServer.url("/").toString())
                .build();

        // Sin Spring: el @CircuitBreaker no actúa aquí (necesita el proxy de Spring); probamos solo la lógica HTTP.
        restConsumer = new UserRestConsumer(restClient);
    }

    @AfterAll
    static void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    // Encola la próxima respuesta que dará el "Usuarios falso".
    private void enqueue(HttpStatus status, String json) {
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(status.value())
                .addHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .setBody(json));
    }

    @Test
    void shouldCallUsersServiceAndMapOwnerToDomain() throws InterruptedException {
        // El JSON tal cual lo devuelve UserResponse en Usuarios (con campos que Plazoleta NO declara, como nombre o documento).
        enqueue(HttpStatus.OK, """
                {"id":7,"nombre":"Ana","apellido":"Gomez","documento":"123","celular":"+573001112233",
                 "fechaNacimiento":"2000-01-01","correo":"ana@mail.com","rol":"PROPIETARIO"}
                """);

        Optional<User> result = restConsumer.findById(7L);

        // La respuesta se convirtió a User de Plazoleta (record -> toDomain).
        assertTrue(result.isPresent());
        assertEquals(7L, result.get().getId());
        assertEquals("PROPIETARIO", result.get().getRol());   // el caso de uso valida este campo (R5)
        assertEquals("+573001112233", result.get().getCelular());
        assertEquals("ana@mail.com", result.get().getCorreo());

        // Lo que realmente llegó al "Usuarios falso": un GET con el id reemplazado en la ruta.
        RecordedRequest request = mockWebServer.takeRequest();
        assertEquals("GET", request.getMethod());
        assertEquals("/api/usuarios/7", request.getPath());
    }

    @Test
    void shouldReturnEmptyWhenUsersServiceAnswers404() throws InterruptedException {
        // Lo que responde el GlobalExceptionHandler de Usuarios cuando el id no existe.
        enqueue(HttpStatus.NOT_FOUND, "{\"message\":\"Usuario no encontrado\"}");

        // El adaptador traduce "404 de otro servicio" al idioma del dominio: caja vacía.
        // El caso de uso luego hace orElseThrow("El propietario no existe").
        assertTrue(restConsumer.findById(999L).isEmpty());

        // Consumimos la petición registrada para que no quede mezclada con el siguiente test.
        assertEquals("/api/usuarios/999", mockWebServer.takeRequest().getPath());
    }

    @Test
    void shouldPropagateServerErrorsInsteadOfHidingThem() throws InterruptedException {
        // Un 500 NO significa "no existe": es una falla del otro servicio. No debe convertirse en Optional.empty().
        enqueue(HttpStatus.INTERNAL_SERVER_ERROR, "{}");

        assertThrows(HttpServerErrorException.class, () -> restConsumer.findById(7L));

        mockWebServer.takeRequest();
    }

    @Test
    void shouldForwardAuthorizationHeaderToUsersService() throws InterruptedException {
        // HU-5: Usuarios exige token en GET /api/usuarios/{id}. El interceptor copia el header de la petición entrante.
        RestClient clientWithInterceptor = RestClient.builder()
                .baseUrl(mockWebServer.url("/").toString())
                .requestInterceptor(RestConsumerConfig.forwardAuthorization())
                .build();
        MockHttpServletRequest incoming = new MockHttpServletRequest();
        incoming.addHeader(HttpHeaders.AUTHORIZATION, "Bearer token-del-admin");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(incoming));
        try {
            enqueue(HttpStatus.OK, "{\"id\":7,\"rol\":\"PROPIETARIO\"}");

            new UserRestConsumer(clientWithInterceptor).findById(7L);

            RecordedRequest sent = mockWebServer.takeRequest();
            assertEquals("Bearer token-del-admin", sent.getHeader(HttpHeaders.AUTHORIZATION));
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }
}
