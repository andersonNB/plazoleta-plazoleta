package com.pragma.plazoleta.api;

import com.pragma.plazoleta.model.exception.ForbiddenException;
import com.pragma.plazoleta.model.exception.InvalidOrderStatusException;
import com.pragma.plazoleta.model.exception.MessagingServiceUnavailableException;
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

// HU-14: PATCH /api/pedidos/{id}/listo (solo EMPLEADO, sin body). La respuesta no muestra el PIN.
@SpringBootTest(classes = TestConfig.class, properties = "jwt.secret=" + JwtTestTokens.SECRET)
class ApiRestMarkOrderReadyTest {

    private static final String URL = "/api/pedidos/1/listo";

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

    private RestTestClient.ResponseSpec patchAs(String rol) {
        return RestTestClient.bindTo(mvc).defaultHeader("Authorization", JwtTestTokens.bearer(20, rol)).build()
                .patch().uri(URL).exchange();
    }

    @Test
    void shouldReturn200WithoutExposingThePin() {
        when(markOrderReadyUseCase.execute(1L, 20L, "20@correo.com")).thenReturn(Order.builder().id(1L).idCliente(9L).idRestaurante(5L)
                .estado(OrderStatus.LISTO).idChef(20L).pin("123456").fecha(LocalDateTime.of(2026, 12, 15, 12, 0))
                .platos(List.of(OrderDish.builder().idPlato(10L).cantidad(2).build())).build());

        patchAs("EMPLEADO")
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.estado").isEqualTo("LISTO")
                .jsonPath("$.pin").doesNotExist();
    }

    @Test
    void shouldReturn503WhenClientCouldNotBeNotified() {
        when(markOrderReadyUseCase.execute(1L, 20L, "20@correo.com"))
                .thenThrow(new MessagingServiceUnavailableException("No se pudo avisar al cliente, intenta de nuevo"));

        patchAs("EMPLEADO")
                .expectStatus().isEqualTo(503)
                .expectBody().jsonPath("$.message").isEqualTo("No se pudo avisar al cliente, intenta de nuevo");
    }

    @Test
    void shouldReturn409WhenOrderIsNotInPreparation() {
        when(markOrderReadyUseCase.execute(1L, 20L, "20@correo.com"))
                .thenThrow(new InvalidOrderStatusException("No se puede pasar el pedido de LISTO a LISTO"));

        patchAs("EMPLEADO").expectStatus().isEqualTo(409);
    }

    @Test
    void shouldReturn403WhenOrderBelongsToAnotherEmployee() {
        when(markOrderReadyUseCase.execute(1L, 20L, "20@correo.com")).thenThrow(new ForbiddenException("El pedido no está asignado a ti"));

        patchAs("EMPLEADO")
                .expectStatus().isForbidden()
                .expectBody().jsonPath("$.message").isEqualTo("El pedido no está asignado a ti");
    }

    @Test
    void shouldReturn403WhenUserIsNotEmployee() {
        patchAs("CLIENTE").expectStatus().isForbidden();
        patchAs("PROPIETARIO").expectStatus().isForbidden();
        verify(markOrderReadyUseCase, never()).execute(any(), any(), any());
    }
}
