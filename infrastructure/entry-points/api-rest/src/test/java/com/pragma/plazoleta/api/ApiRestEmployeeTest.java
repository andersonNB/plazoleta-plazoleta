package com.pragma.plazoleta.api;

import com.pragma.plazoleta.model.employeerestaurant.EmployeeRestaurant;
import com.pragma.plazoleta.model.exception.ForbiddenException;
import com.pragma.plazoleta.model.exception.NotFoundException;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.usecase.createdish.CreateDishUseCase;
import com.pragma.plazoleta.usecase.deliverorder.DeliverOrderUseCase;
import com.pragma.plazoleta.usecase.cancelorder.CancelOrderUseCase;
import com.pragma.plazoleta.usecase.orderefficiency.OrderEfficiencyUseCase;
import com.pragma.plazoleta.usecase.createrestaurant.CreateRestaurantUseCase;
import com.pragma.plazoleta.usecase.getrestaurant.GetRestaurantUseCase;
import com.pragma.plazoleta.usecase.listdishes.ListDishesUseCase;
import com.pragma.plazoleta.usecase.listorders.ListOrdersUseCase;
import com.pragma.plazoleta.usecase.createorder.CreateOrderUseCase;
import com.pragma.plazoleta.usecase.listrestaurants.ListRestaurantsUseCase;
import com.pragma.plazoleta.usecase.markorderready.MarkOrderReadyUseCase;
import com.pragma.plazoleta.usecase.registeremployee.RegisterEmployeeUseCase;
import com.pragma.plazoleta.usecase.updatedish.UpdateDishUseCase;
import com.pragma.plazoleta.usecase.assignorder.AssignOrderUseCase;
import com.pragma.plazoleta.usecase.changedishstatus.ChangeDishStatusUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

// HU-6 (Plazoleta): GET /api/restaurantes/{id} (lo usa Usuarios) y POST /api/restaurantes/{id}/empleados.
@SpringBootTest(classes = TestConfig.class, properties = "jwt.secret=" + JwtTestTokens.SECRET)
class ApiRestEmployeeTest {

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private GetRestaurantUseCase getRestaurantUseCase;
    @MockitoBean
    private RegisterEmployeeUseCase registerEmployeeUseCase;
    // ApiRest los necesita para arrancar.
    @MockitoBean
    private CreateRestaurantUseCase createRestaurantUseCase;
    @MockitoBean
    private CreateDishUseCase createDishUseCase;
    @MockitoBean
    private UpdateDishUseCase updateDishUseCase;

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

    // ApiRest lo necesita para arrancar.
    @MockitoBean
    private ListOrdersUseCase listOrdersUseCase;

    // ApiRest lo necesita para arrancar.
    @MockitoBean
    private AssignOrderUseCase assignOrderUseCase;
    @MockitoBean
    private MarkOrderReadyUseCase markOrderReadyUseCase;
    @MockitoBean
    private DeliverOrderUseCase deliverOrderUseCase;
    @MockitoBean
    private CancelOrderUseCase cancelOrderUseCase;
    @MockitoBean
    private OrderEfficiencyUseCase orderEfficiencyUseCase;

    private MockMvc mvc;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    private RestTestClient clientAs(long userId, String rol) {
        return RestTestClient.bindTo(mvc).defaultHeader("Authorization", JwtTestTokens.bearer(userId, rol)).build();
    }

    private RestTestClient.ResponseSpec register(RestTestClient client, String json) {
        return client.post().uri("/api/restaurantes/5/empleados").contentType(MediaType.APPLICATION_JSON)
                .body(json).exchange();
    }

    @Test
    void shouldReturnRestaurantWithOwnerId() {
        when(getRestaurantUseCase.execute(5L)).thenReturn(Restaurant.builder().id(5L).nombre("Sabor").idPropietario(7L).build());

        // Cualquier usuario autenticado puede consultarlo (Usuarios lo llama con el token del propietario).
        clientAs(7, "PROPIETARIO").get().uri("/api/restaurantes/5").exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.idPropietario").isEqualTo(7);
    }

    @Test
    void shouldReturn404WhenRestaurantDoesNotExist() {
        when(getRestaurantUseCase.execute(99L)).thenThrow(new NotFoundException("El restaurante no existe"));

        clientAs(7, "PROPIETARIO").get().uri("/api/restaurantes/99").exchange().expectStatus().isNotFound();
    }

    @Test
    void shouldReturn201WhenOwnerRegistersEmployee() {
        when(registerEmployeeUseCase.execute(5L, 20L, 7L))
                .thenReturn(EmployeeRestaurant.builder().id(1L).idEmpleado(20L).idRestaurante(5L).build());

        register(clientAs(7, "PROPIETARIO"), "{\"idEmpleado\":20}")
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.idEmpleado").isEqualTo(20)
                .jsonPath("$.idRestaurante").isEqualTo(5);

        // El id del propietario sale del token (sub = 7).
        verify(registerEmployeeUseCase).execute(5L, 20L, 7L);
    }

    @Test
    void shouldReturn403WhenAdminTriesToRegisterEmployee() {
        register(clientAs(1, "ADMINISTRADOR"), "{\"idEmpleado\":20}").expectStatus().isForbidden();
        verify(registerEmployeeUseCase, never()).execute(any(), any(), any());
    }

    @Test
    void shouldReturn403WhenRestaurantIsNotFromCaller() {
        when(registerEmployeeUseCase.execute(5L, 20L, 8L))
                .thenThrow(new ForbiddenException("No eres el propietario de este restaurante"));

        register(clientAs(8, "PROPIETARIO"), "{\"idEmpleado\":20}")
                .expectStatus().isForbidden()
                .expectBody().jsonPath("$.message").isEqualTo("No eres el propietario de este restaurante");
    }
}
