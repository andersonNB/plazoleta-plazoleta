package com.pragma.plazoleta.api;

import com.pragma.plazoleta.model.exception.ForbiddenException;
import com.pragma.plazoleta.model.exception.InvalidOrderStatusException;
import com.pragma.plazoleta.model.exception.BusinessException;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.OrderDish;
import com.pragma.plazoleta.model.order.OrderStatus;
import com.pragma.plazoleta.usecase.assignorder.AssignOrderUseCase;
import com.pragma.plazoleta.usecase.changedishstatus.ChangeDishStatusUseCase;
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

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

// HU-15: PATCH /api/pedidos/{id}/entregar con {"pin": "..."} (solo EMPLEADO). El empleado sale del token.
@SpringBootTest(classes = TestConfig.class, properties = "jwt.secret=" + JwtTestTokens.SECRET)
class ApiRestDeliverOrderTest {

    private static final String URL = "/api/pedidos/1/entregar";

    @Autowired
    private WebApplicationContext context;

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
    // ApiRest los necesita para arrancar.
    @MockitoBean
    private CreateOrderUseCase createOrderUseCase;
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

    private RestTestClient.ResponseSpec patchAs(String rol, String body) {
        return RestTestClient.bindTo(mvc).defaultHeader("Authorization", JwtTestTokens.bearer(20, rol)).build()
                .patch().uri(URL).contentType(MediaType.APPLICATION_JSON).body(body).exchange();
    }

    private static final String BODY = "{\"pin\": \"123456\"}";

    @Test
    void shouldReturn200WithTheDeliveredOrder() {
        when(deliverOrderUseCase.execute(1L, "123456", 20L, "20@correo.com")).thenReturn(Order.builder().id(1L).idCliente(9L).idRestaurante(5L)
                .estado(OrderStatus.ENTREGADO).idChef(20L).pin("123456").fecha(LocalDateTime.of(2026, 12, 15, 12, 0))
                .platos(List.of(OrderDish.builder().idPlato(10L).cantidad(2).build())).build());

        patchAs("EMPLEADO", BODY)
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.estado").isEqualTo("ENTREGADO")
                .jsonPath("$.pin").doesNotExist();
    }

    @Test
    void shouldReturn400WhenPinIsWrong() {
        when(deliverOrderUseCase.execute(1L, "123456", 20L, "20@correo.com")).thenThrow(new BusinessException("El PIN no es correcto"));

        patchAs("EMPLEADO", BODY)
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.message").isEqualTo("El PIN no es correcto");
    }

    @Test
    void shouldPassNullPinWhenBodyHasNoPin() {
        when(deliverOrderUseCase.execute(1L, null, 20L, "20@correo.com")).thenThrow(new BusinessException("El PIN es obligatorio"));

        patchAs("EMPLEADO", "{}")
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.message").isEqualTo("El PIN es obligatorio");
    }

    @Test
    void shouldReturn409WhenOrderIsNotReady() {
        when(deliverOrderUseCase.execute(1L, "123456", 20L, "20@correo.com"))
                .thenThrow(new InvalidOrderStatusException("No se puede pasar el pedido de ENTREGADO a ENTREGADO"));

        patchAs("EMPLEADO", BODY).expectStatus().isEqualTo(409);
    }

    @Test
    void shouldReturn403WhenOrderIsFromAnotherRestaurant() {
        when(deliverOrderUseCase.execute(1L, "123456", 20L, "20@correo.com")).thenThrow(new ForbiddenException("El pedido no es de tu restaurante"));

        patchAs("EMPLEADO", BODY).expectStatus().isForbidden();
    }

    @Test
    void shouldReturn403WhenUserIsNotEmployee() {
        patchAs("CLIENTE", BODY).expectStatus().isForbidden();
        patchAs("PROPIETARIO", BODY).expectStatus().isForbidden();
        verify(deliverOrderUseCase, never()).execute(any(), any(), any(), any());
    }
}
