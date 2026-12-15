package com.pragma.plazoleta.api;

import com.pragma.plazoleta.model.exception.RestaurantAlreadyExistsException;
import com.pragma.plazoleta.model.exception.BusinessException;
import com.pragma.plazoleta.model.exception.UserServiceUnavailableException;
import com.pragma.plazoleta.model.restaurant.Restaurant;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.context.WebApplicationContext;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

// Test del entry point: levanta SOLO la capa web (TestConfig) y simula el caso de uso.
// Aquí se prueba HTTP: ruta, validaciones R1-R4 del DTO, status y JSON. R5 es del caso de uso (CreateRestaurantUseCaseTest).
@SpringBootTest(classes = TestConfig.class, properties = "jwt.secret=" + JwtTestTokens.SECRET)
class ApiRestTest {

    private static final String URL = "/api/restaurantes";

    @Autowired
    private WebApplicationContext context;

    // Mock del caso de uso dentro del contexto de Spring: sin él, ApiRest no arranca (no hay BD ni Usuarios aquí).
    @MockitoBean
    private CreateRestaurantUseCase createRestaurantUseCase;

    // ApiRest también necesita este caso de uso para arrancar (HU-3).
    @MockitoBean
    private CreateDishUseCase createDishUseCase;

    // Cliente HTTP de pruebas: como fetch() contra la API, en memoria.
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
        // HU-5: crear restaurante es solo del ADMINISTRADOR; por defecto los tests van con su token.
        client = clientAs(1, "ADMINISTRADOR");
    }

    // Cliente que manda el token de un usuario con ese id y rol.
    private RestTestClient clientAs(long userId, String rol) {
        return RestTestClient.bindTo(mvc).defaultHeader("Authorization", JwtTestTokens.bearer(userId, rol)).build();
    }

    // Cliente sin token: para probar el 401.
    private RestTestClient anonymous() {
        return RestTestClient.bindTo(mvc).build();
    }

    // JSON válido; cada test cambia solo el campo que le interesa.
    private String body(String nombre, String nit, String telefono) {
        return """
                {"nombre":"%s","nit":"%s","direccion":"Calle 1 # 2-3","telefono":"%s",
                 "urlLogo":"https://logo.png","idPropietario":7}
                """.formatted(nombre, nit, telefono);
    }

    // Envía el POST con el JSON dado.
    private RestTestClient.ResponseSpec post(String json) {
        return client.post().uri(URL)
                .contentType(MediaType.APPLICATION_JSON)
                .body(json)
                .exchange();
    }

    @Test
    void shouldReturn201WithCreatedRestaurant() {
        // El mock devuelve lo que recibe, con el id que pondría la BD.
        when(createRestaurantUseCase.execute(any(Restaurant.class)))
                .thenAnswer(inv -> ((Restaurant) inv.getArgument(0)).toBuilder().id(1L).build());

        post(body("Sabor 21", "900123456", "+573005698325"))
                .expectStatus().isCreated()                                  // 201
                .expectBody()
                .jsonPath("$.id").isEqualTo(1)                               // id generado
                .jsonPath("$.nombre").isEqualTo("Sabor 21")                  // nombre con números es válido (R4)
                .jsonPath("$.idPropietario").isEqualTo(7)                    // el DTO -> Restaurant pasó el propietario
                .jsonPath("$.urlLogo").isEqualTo("https://logo.png");
    }

    @Test
    void shouldReturn400WithMessageWhenNameIsOnlyNumbers() {
        // R4: "21" es solo números.
        post(body("21", "900123456", "+573005698325"))
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.message").isEqualTo("El nombre no puede ser solo números");  // mensaje del campo, no genérico

        // La validación de FORMA cortó antes: el caso de uso ni se enteró.
        verify(createRestaurantUseCase, never()).execute(any());
    }

    @Test
    void shouldAcceptNameStartingWithLettersAndEndingWithNumbers() {
        // R4, caso de la guía: "La 14" es válido.
        when(createRestaurantUseCase.execute(any(Restaurant.class))).thenAnswer(inv -> inv.getArgument(0));

        post(body("La 14", "900123456", "+573005698325")).expectStatus().isCreated();
    }

    @Test
    void shouldReturn400WhenNitHasLetters() {
        // R2: NIT solo numérico.
        post(body("Sabor 21", "900ABC", "+573005698325"))
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.message").isEqualTo("El NIT debe ser numérico");
    }

    @Test
    void shouldReturn400WhenPhoneIsTooLong() {
        // R3: 14 caracteres ("+" + 13 dígitos).
        post(body("Sabor 21", "900123456", "+5730056983251"))
                .expectStatus().isBadRequest();
    }

    @Test
    void shouldReturn400WhenRequiredFieldsAreMissing() {
        // R1: solo viene el nombre; faltan los demás obligatorios (incluido idPropietario, @NotNull).
        post("{\"nombre\":\"Sabor 21\"}")
                .expectStatus().isBadRequest();

        verify(createRestaurantUseCase, never()).execute(any());
    }

    @Test
    void shouldReturn400WithMessageWhenOwnerIsNotValid() {
        // R5: el caso de uso rechaza (usuario sin rol PROPIETARIO) -> BusinessException -> 400 con su mensaje.
        when(createRestaurantUseCase.execute(any(Restaurant.class)))
                .thenThrow(new BusinessException("El usuario no tiene rol PROPIETARIO"));

        post(body("Sabor 21", "900123456", "+573005698325"))
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.message").isEqualTo("El usuario no tiene rol PROPIETARIO");
    }

    @Test
    void shouldReturn503WhenUsersServiceIsDown() {
        // Fallback del circuit breaker: Usuarios caído -> excepción propia -> 503 (gana al handler de BusinessException).
        when(createRestaurantUseCase.execute(any(Restaurant.class)))
                .thenThrow(new UserServiceUnavailableException("El servicio de usuarios no está disponible"));

        post(body("Sabor 21", "900123456", "+573005698325"))
                .expectStatus().isEqualTo(503)
                .expectBody()
                .jsonPath("$.message").isEqualTo("El servicio de usuarios no está disponible");
    }

    @Test
    void shouldReturn503WhenConnectionToUsersFails() {
        // Red de seguridad: si el fallback no actuara, RestClient lanza ResourceAccessException (conexión rechazada).
        when(createRestaurantUseCase.execute(any(Restaurant.class)))
                .thenThrow(new ResourceAccessException("Connection refused"));

        post(body("Sabor 21", "900123456", "+573005698325"))
                .expectStatus().isEqualTo(503);
    }

    // ---------- HU-5: seguridad ----------

    @Test
    void shouldReturn401WhenCreatingRestaurantWithoutToken() {
        anonymous().post().uri(URL).contentType(MediaType.APPLICATION_JSON)
                .body(body("Sabor 21", "900123456", "+573005698325")).exchange()
                .expectStatus().isUnauthorized();
        verify(createRestaurantUseCase, never()).execute(any());
    }

    @Test
    void shouldReturn403WhenOwnerTriesToCreateRestaurant() {
        // Token válido, pero rol PROPIETARIO: solo el ADMINISTRADOR crea restaurantes.
        clientAs(7, "PROPIETARIO").post().uri(URL).contentType(MediaType.APPLICATION_JSON)
                .body(body("Sabor 21", "900123456", "+573005698325")).exchange()
                .expectStatus().isForbidden();
        verify(createRestaurantUseCase, never()).execute(any());
    }

    @Test
    void shouldReturn401WhenTokenIsSignedWithAnotherSecret() {
        // Token "falso": firma inválida -> el decoder lo rechaza.
        RestTestClient.bindTo(mvc).defaultHeader("Authorization", "Bearer abc.def.ghi").build()
                .post().uri(URL).contentType(MediaType.APPLICATION_JSON)
                .body(body("Sabor 21", "900123456", "+573005698325")).exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void shouldReturn409WhenNitAlreadyExists() {
        // HU-2 c3: conflicto con un dato que ya existe -> 409 con su mensaje, no un error genérico.
        when(createRestaurantUseCase.execute(any(Restaurant.class)))
                .thenThrow(new RestaurantAlreadyExistsException("Ya existe un restaurante con ese NIT"));

        post(body("Sabor 21", "900123456", "+573005698325"))
                .expectStatus().isEqualTo(409)
                .expectBody()
                .jsonPath("$.message").isEqualTo("Ya existe un restaurante con ese NIT");
    }
}
