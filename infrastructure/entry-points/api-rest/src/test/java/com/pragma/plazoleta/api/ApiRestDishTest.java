package com.pragma.plazoleta.api;

import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.exception.ForbiddenException;
import com.pragma.plazoleta.model.exception.NotFoundException;
import com.pragma.plazoleta.usecase.createdish.CreateDishUseCase;
import com.pragma.plazoleta.usecase.createrestaurant.CreateRestaurantUseCase;
import com.pragma.plazoleta.usecase.updatedish.UpdateDishUseCase;
import com.pragma.plazoleta.usecase.getrestaurant.GetRestaurantUseCase;
import com.pragma.plazoleta.usecase.listdishes.ListDishesUseCase;
import com.pragma.plazoleta.usecase.createorder.CreateOrderUseCase;
import com.pragma.plazoleta.usecase.listrestaurants.ListRestaurantsUseCase;
import com.pragma.plazoleta.usecase.registeremployee.RegisterEmployeeUseCase;
import com.pragma.plazoleta.usecase.changedishstatus.ChangeDishStatusUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

// HU-3: POST /api/platos. Prueba HTTP: validaciones del DTO (R1, R2), status y JSON. R3/R4/R6 van en CreateDishUseCaseTest.
@SpringBootTest(classes = TestConfig.class, properties = "jwt.secret=" + JwtTestTokens.SECRET)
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

    // HU-6: ApiRest también los necesita para arrancar.
    @MockitoBean
    private GetRestaurantUseCase getRestaurantUseCase;
    @MockitoBean
    private RegisterEmployeeUseCase registerEmployeeUseCase;

    private RestTestClient client;

    // ApiRest lo necesita para arrancar.
    @MockitoBean
    private ChangeDishStatusUseCase changeDishStatusUseCase;

    // HU-9: ApiRest lo necesita para arrancar.
    @MockitoBean
    private ListRestaurantsUseCase listRestaurantsUseCase;

    // HU-10: ApiRest lo necesita para arrancar.
    @MockitoBean
    private ListDishesUseCase listDishesUseCase;

    // ApiRest lo necesita para arrancar.
    @MockitoBean
    private CreateOrderUseCase createOrderUseCase;

    private MockMvc mvc;

    @BeforeEach
    void setup() {
        // apply(springSecurity()): mete los filtros de seguridad en el MockMvc (sin esto no hay 401/403).
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        // HU-5: platos son del PROPIETARIO; por defecto van con el token del usuario 7.
        client = clientAs(7, "PROPIETARIO");
    }

    // Cliente que manda el token de un usuario con ese id y rol.
    private RestTestClient clientAs(long userId, String rol) {
        return RestTestClient.bindTo(mvc).defaultHeader("Authorization", JwtTestTokens.bearer(userId, rol)).build();
    }

    // Cliente sin token: para probar el 401.
    private RestTestClient anonymous() {
        return RestTestClient.bindTo(mvc).build();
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
        when(createDishUseCase.execute(any(Dish.class), eq(7L)))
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
        verify(createDishUseCase).execute(captor.capture(), eq(7L));
        assertNull(captor.getValue().getActivo());
        assertEquals(25000, captor.getValue().getPrecio());
    }

    @Test
    void shouldReturn400WhenPriceIsZero() {
        post(body("0"))
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.message").isEqualTo("El precio debe ser mayor que 0");
        verify(createDishUseCase, never()).execute(any(), any());
    }

    @Test
    void shouldReturn400WhenPriceIsNegative() {
        post(body("-500")).expectStatus().isBadRequest();
        verify(createDishUseCase, never()).execute(any(), any());
    }

    @Test
    void shouldReturn400WhenPriceHasDecimals() {
        // Con Integer, Jackson convertiría 1500.5 en 1500 sin avisar; con BigDecimal + @Digits se rechaza.
        post(body("1500.5"))
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.message").isEqualTo("El precio debe ser un número entero");
        verify(createDishUseCase, never()).execute(any(), any());
    }

    @Test
    void shouldReturn400WhenRequiredFieldsAreMissing() {
        post("{\"nombre\":\"Bandeja\"}").expectStatus().isBadRequest();
        verify(createDishUseCase, never()).execute(any(), any());
    }

    @Test
    void shouldReturn404WhenRestaurantOrCategoryDoesNotExist() {
        when(createDishUseCase.execute(any(Dish.class), eq(7L))).thenThrow(new NotFoundException("El restaurante no existe"));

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
        when(updateDishUseCase.execute(10L, 30000, "Nueva", 7L)).thenReturn(Dish.builder().id(10L).nombre("Bandeja")
                .precio(30000).descripcion("Nueva").idCategoria(2L).idRestaurante(5L).activo(true).build());

        // "nombre" viaja en el JSON, pero UpdateDishRequest no lo tiene: Jackson lo ignora (R1).
        patch("10", "{\"precio\":30000,\"descripcion\":\"Nueva\",\"nombre\":\"Hack\"}")
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.precio").isEqualTo(30000)
                .jsonPath("$.descripcion").isEqualTo("Nueva")
                .jsonPath("$.nombre").isEqualTo("Bandeja");

        verify(updateDishUseCase).execute(10L, 30000, "Nueva", 7L);
    }

    @Test
    void shouldReturn400WhenUpdatePriceIsZero() {
        // Requiere @Valid en el parámetro del PATCH; sin él, la validación del DTO no corre.
        patch("10", "{\"precio\":0,\"descripcion\":\"Nueva\"}")
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.message").isEqualTo("El precio debe ser mayor que 0");
        verify(updateDishUseCase, never()).execute(any(), any(), any(), any());
    }

    @Test
    void shouldReturn400WhenUpdateDescriptionIsMissing() {
        patch("10", "{\"precio\":30000}").expectStatus().isBadRequest();
        verify(updateDishUseCase, never()).execute(any(), any(), any(), any());
    }

    @Test
    void shouldReturn404WhenUpdatingNonExistingDish() {
        when(updateDishUseCase.execute(99L, 30000, "Nueva", 7L)).thenThrow(new NotFoundException("El plato no existe"));

        patch("99", "{\"precio\":30000,\"descripcion\":\"Nueva\"}")
                .expectStatus().isNotFound()
                .expectBody().jsonPath("$.message").isEqualTo("El plato no existe");
    }

    @Test
    void shouldReturn400WhenDishIdIsNotANumber() {
        patch("abc", "{\"precio\":30000,\"descripcion\":\"Nueva\"}").expectStatus().isBadRequest();
        verify(updateDishUseCase, never()).execute(any(), any(), any(), any());
    }

    // ---------- HU-5: seguridad ----------

    @Test
    void shouldPassOwnerIdFromTokenToUseCase() {
        // El id del dueño sale del token (sub), nunca del JSON: así nadie se hace pasar por otro.
        when(createDishUseCase.execute(any(Dish.class), eq(42L))).thenAnswer(inv -> inv.getArgument(0));

        clientAs(42, "PROPIETARIO").post().uri(URL).contentType(MediaType.APPLICATION_JSON).body(body("25000"))
                .exchange().expectStatus().isCreated();

        verify(createDishUseCase).execute(any(Dish.class), eq(42L));
    }

    @Test
    void shouldReturn401WhenCreatingDishWithoutToken() {
        anonymous().post().uri(URL).contentType(MediaType.APPLICATION_JSON).body(body("25000"))
                .exchange().expectStatus().isUnauthorized();
        verify(createDishUseCase, never()).execute(any(), any());
    }

    @Test
    void shouldReturn403WhenAdminTriesToCreateDish() {
        clientAs(1, "ADMINISTRADOR").post().uri(URL).contentType(MediaType.APPLICATION_JSON).body(body("25000"))
                .exchange().expectStatus().isForbidden();
        verify(createDishUseCase, never()).execute(any(), any());
    }

    @Test
    void shouldReturn403WhenClientTriesToUpdateDish() {
        clientAs(3, "CLIENTE").patch().uri(URL + "/10").contentType(MediaType.APPLICATION_JSON)
                .body("{\"precio\":30000,\"descripcion\":\"Nueva\"}")
                .exchange().expectStatus().isForbidden();
        verify(updateDishUseCase, never()).execute(any(), any(), any(), any());
    }

    @Test
    void shouldReturn403WhenOwnerIsNotOwnerOfTheRestaurant() {
        // Rol correcto, pero el caso de uso detecta que el restaurante es de otro -> ForbiddenException -> 403.
        when(createDishUseCase.execute(any(Dish.class), eq(7L)))
                .thenThrow(new ForbiddenException("No eres el propietario de este restaurante"));

        post(body("25000"))
                .expectStatus().isForbidden()
                .expectBody().jsonPath("$.message").isEqualTo("No eres el propietario de este restaurante");
    }

    // ---------- HU-7: PATCH /api/platos/{id}/estado ----------

    private RestTestClient.ResponseSpec patchStatus(RestTestClient c, String json) {
        return c.patch().uri(URL + "/10/estado").contentType(MediaType.APPLICATION_JSON).body(json).exchange();
    }

    @Test
    void shouldReturn200WhenOwnerDeactivatesDish() {
        when(changeDishStatusUseCase.execute(10L, false, 7L))
                .thenReturn(Dish.builder().id(10L).nombre("Bandeja").activo(false).build());

        patchStatus(client, "{\"activo\":false}")
                .expectStatus().isOk()
                .expectBody().jsonPath("$.activo").isEqualTo(false);
    }

    @Test
    void shouldReturn400WhenStatusIsMissing() {
        patchStatus(client, "{}").expectStatus().isBadRequest();
        verify(changeDishStatusUseCase, never()).execute(any(), any(), any());
    }

    @Test
    void shouldReturn403WhenClientTriesToChangeStatus() {
        patchStatus(clientAs(3, "CLIENTE"), "{\"activo\":false}").expectStatus().isForbidden();
        verify(changeDishStatusUseCase, never()).execute(any(), any(), any());
    }
}
