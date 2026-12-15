package com.pragma.plazoleta.api;

import com.pragma.plazoleta.model.exception.BusinessException;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.OrderStatus;
import com.pragma.plazoleta.usecase.changedishstatus.ChangeDishStatusUseCase;
import com.pragma.plazoleta.usecase.createdish.CreateDishUseCase;
import com.pragma.plazoleta.usecase.createorder.CreateOrderUseCase;
import com.pragma.plazoleta.usecase.createrestaurant.CreateRestaurantUseCase;
import com.pragma.plazoleta.usecase.getrestaurant.GetRestaurantUseCase;
import com.pragma.plazoleta.usecase.listdishes.ListDishesUseCase;
import com.pragma.plazoleta.usecase.listrestaurants.ListRestaurantsUseCase;
import com.pragma.plazoleta.usecase.registeremployee.RegisterEmployeeUseCase;
import com.pragma.plazoleta.usecase.updatedish.UpdateDishUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

// HU-11: POST /api/pedidos. Validaciones del DTO, solo CLIENTE y cliente tomado del token.
@SpringBootTest(classes = TestConfig.class, properties = "jwt.secret=" + JwtTestTokens.SECRET)
class ApiRestCreateOrderTest {

    private static final String ORDER_JSON = """
            {"idRestaurante":5,"idCliente":999,"platos":[{"idPlato":10,"cantidad":2},{"idPlato":11,"cantidad":1}]}
            """;

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private CreateOrderUseCase createOrderUseCase;
    // ApiRest los necesita para arrancar.
    @MockitoBean
    private CreateRestaurantUseCase createRestaurantUseCase;
    @MockitoBean
    private GetRestaurantUseCase getRestaurantUseCase;
    @MockitoBean
    private ListRestaurantsUseCase listRestaurantsUseCase;
    @MockitoBean
    private RegisterEmployeeUseCase registerEmployeeUseCase;
    @MockitoBean
    private CreateDishUseCase createDishUseCase;
    @MockitoBean
    private UpdateDishUseCase updateDishUseCase;
    @MockitoBean
    private ChangeDishStatusUseCase changeDishStatusUseCase;
    @MockitoBean
    private ListDishesUseCase listDishesUseCase;

    private MockMvc mvc;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    private RestTestClient.ResponseSpec postAs(long userId, String rol, String json) {
        return RestTestClient.bindTo(mvc).defaultHeader("Authorization", JwtTestTokens.bearer(userId, rol)).build()
                .post().uri("/api/pedidos").contentType(MediaType.APPLICATION_JSON).body(json).exchange();
    }

    @Test
    void shouldReturn201WithPendingOrderAndClientFromToken() {
        when(createOrderUseCase.execute(any(Order.class), eq(9L))).thenAnswer(inv -> ((Order) inv.getArgument(0)).toBuilder()
                .id(1L).idCliente(9L).estado(OrderStatus.PENDIENTE).fecha(LocalDateTime.now()).build());

        postAs(9, "CLIENTE", ORDER_JSON)
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo(1)
                .jsonPath("$.estado").isEqualTo("PENDIENTE")
                .jsonPath("$.idCliente").isEqualTo(9)
                .jsonPath("$.idRestaurante").isEqualTo(5)
                .jsonPath("$.platos.length()").isEqualTo(2)
                .jsonPath("$.platos[0].cantidad").isEqualTo(2);

        // El idCliente 999 del body no existe en el DTO: el cliente es el del token (sub = 9).
        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(createOrderUseCase).execute(captor.capture(), eq(9L));
        assertNull(captor.getValue().getIdCliente());
        assertEquals(11L, captor.getValue().getPlatos().get(1).getIdPlato());
    }

    @Test
    void shouldReturn400WhenQuantityIsZero() {
        postAs(9, "CLIENTE", "{\"idRestaurante\":5,\"platos\":[{\"idPlato\":10,\"cantidad\":0}]}")
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.message").isEqualTo("La cantidad debe ser mayor que 0");
        verify(createOrderUseCase, never()).execute(any(), any());
    }

    @Test
    void shouldReturn400WhenDishListIsEmpty() {
        postAs(9, "CLIENTE", "{\"idRestaurante\":5,\"platos\":[]}")
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.message").isEqualTo("El pedido debe tener al menos un plato");
        verify(createOrderUseCase, never()).execute(any(), any());
    }

    @Test
    void shouldReturn400WhenRestaurantIsMissing() {
        postAs(9, "CLIENTE", "{\"platos\":[{\"idPlato\":10,\"cantidad\":1}]}")
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.message").isEqualTo("El restaurante es obligatorio");
        verify(createOrderUseCase, never()).execute(any(), any());
    }

    @Test
    void shouldReturn400WhenClientHasOrderInProgress() {
        when(createOrderUseCase.execute(any(Order.class), eq(9L))).thenThrow(new BusinessException("Ya tienes un pedido en proceso"));

        postAs(9, "CLIENTE", ORDER_JSON)
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.message").isEqualTo("Ya tienes un pedido en proceso");
    }

    @Test
    void shouldReturn403WhenOwnerTriesToOrder() {
        postAs(7, "PROPIETARIO", ORDER_JSON).expectStatus().isForbidden();
        verify(createOrderUseCase, never()).execute(any(), any());
    }
}
