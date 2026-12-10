package com.pragma.plazoleta.api;

import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.exception.NotFoundException;
import com.pragma.plazoleta.usecase.createdish.CreateDishUseCase;
import com.pragma.plazoleta.usecase.createrestaurant.CreateRestaurantUseCase;
import com.pragma.plazoleta.usecase.updatedish.UpdateDishUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// HU-3: POST /api/platos. Prueba HTTP: validaciones del DTO (R1, R2), status y JSON. R3/R4/R6 van en CreateDishUseCaseTest.
@SpringBootTest(classes = TestConfig.class)
class ApiRestDishTest {

    private static final String URL = "/api/platos";

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private CreateDishUseCase createDishUseCase;

    // ApiRest lo necesita para arrancar aunque aquí no se use.
    @MockitoBean
    private CreateRestaurantUseCase createRestaurantUseCase;

    // ApiRest también lo necesita para arrancar (HU-4).
    @MockitoBean
    private UpdateDishUseCase updateDishUseCase;

    private RestTestClient client;

    @BeforeEach
    void setup() {
        client = RestTestClient.bindToApplicationContext(context).build();
    }

    // JSON válido; "precio" va como texto crudo para poder mandar 0, -1 o 1500.5.
    private String body(String precio) {
        return """
                {"nombre":"Bandeja","precio":%s,"descripcion":"Típica","urlImagen":"https://img.png",
                 "idCategoria":2,"idRestaurante":5,"activo":false}
                """.formatted(precio);
    }

    private RestTestClient.ResponseSpec post(String json) {
        return client.post().uri(URL).contentType(MediaType.APPLICATION_JSON).body(json).exchange();
    }

    @Test
    void shouldReturn201WithCreatedDish() {
        when(createDishUseCase.execute(any(Dish.class)))
                .thenAnswer(inv -> ((Dish) inv.getArgument(0)).toBuilder().id(10L).activo(true).build());

        post(body("25000"))
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo(10)
                .jsonPath("$.precio").isEqualTo(25000)
                .jsonPath("$.idCategoria").isEqualTo(2)
                .jsonPath("$.idRestaurante").isEqualTo(5)
                .jsonPath("$.activo").isEqualTo(true);

        // El "activo":false del JSON se ignora: el DTO no tiene ese campo, lo decide el caso de uso.
        ArgumentCaptor<Dish> captor = ArgumentCaptor.forClass(Dish.class);
        verify(createDishUseCase).execute(captor.capture());
        assertNull(captor.getValue().getActivo());
        assertEquals(25000, captor.getValue().getPrecio());
    }

    @Test
    void shouldReturn400WhenPriceIsZero() {
        post(body("0"))
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.message").isEqualTo("El precio debe ser mayor que 0");
        verify(createDishUseCase, never()).execute(any());
    }

    @Test
    void shouldReturn400WhenPriceIsNegative() {
        post(body("-500")).expectStatus().isBadRequest();
        verify(createDishUseCase, never()).execute(any());
    }

    @Test
    void shouldReturn400WhenPriceHasDecimals() {
        // Con Integer, Jackson convertiría 1500.5 en 1500 sin avisar; con BigDecimal + @Digits se rechaza.
        post(body("1500.5"))
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.message").isEqualTo("El precio debe ser un número entero");
        verify(createDishUseCase, never()).execute(any());
    }

    @Test
    void shouldReturn400WhenRequiredFieldsAreMissing() {
        post("{\"nombre\":\"Bandeja\"}").expectStatus().isBadRequest();
        verify(createDishUseCase, never()).execute(any());
    }

    @Test
    void shouldReturn404WhenRestaurantOrCategoryDoesNotExist() {
        when(createDishUseCase.execute(any(Dish.class))).thenThrow(new NotFoundException("El restaurante no existe"));

        post(body("25000"))
                .expectStatus().isNotFound()
                .expectBody().jsonPath("$.message").isEqualTo("El restaurante no existe");
    }

    // ---------- HU-4: PATCH /api/platos/{id} ----------

    private RestTestClient.ResponseSpec patch(String id, String json) {
        return client.patch().uri(URL + "/" + id).contentType(MediaType.APPLICATION_JSON).body(json).exchange();
    }

    @Test
    void shouldReturn200WithUpdatedDishAndIgnoreName() {
        when(updateDishUseCase.execute(10L, 30000, "Nueva")).thenReturn(Dish.builder().id(10L).nombre("Bandeja")
                .precio(30000).descripcion("Nueva").idCategoria(2L).idRestaurante(5L).activo(true).build());

        // "nombre" viaja en el JSON, pero UpdateDishRequest no lo tiene: Jackson lo ignora (R1).
        patch("10", "{\"precio\":30000,\"descripcion\":\"Nueva\",\"nombre\":\"Hack\"}")
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.precio").isEqualTo(30000)
                .jsonPath("$.descripcion").isEqualTo("Nueva")
                .jsonPath("$.nombre").isEqualTo("Bandeja");

        verify(updateDishUseCase).execute(10L, 30000, "Nueva");
    }

    @Test
    void shouldReturn400WhenUpdatePriceIsZero() {
        // Requiere @Valid en el parámetro del PATCH; sin él, la validación del DTO no corre.
        patch("10", "{\"precio\":0,\"descripcion\":\"Nueva\"}")
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.message").isEqualTo("El precio debe ser mayor que 0");
        verify(updateDishUseCase, never()).execute(any(), any(), any());
    }

    @Test
    void shouldReturn400WhenUpdateDescriptionIsMissing() {
        patch("10", "{\"precio\":30000}").expectStatus().isBadRequest();
        verify(updateDishUseCase, never()).execute(any(), any(), any());
    }

    @Test
    void shouldReturn404WhenUpdatingNonExistingDish() {
        when(updateDishUseCase.execute(99L, 30000, "Nueva")).thenThrow(new NotFoundException("El plato no existe"));

        patch("99", "{\"precio\":30000,\"descripcion\":\"Nueva\"}")
                .expectStatus().isNotFound()
                .expectBody().jsonPath("$.message").isEqualTo("El plato no existe");
    }

    @Test
    void shouldReturn400WhenDishIdIsNotANumber() {
        patch("abc", "{\"precio\":30000,\"descripcion\":\"Nueva\"}").expectStatus().isBadRequest();
        verify(updateDishUseCase, never()).execute(any(), any(), any());
    }
}
