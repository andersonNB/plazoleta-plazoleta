package com.pragma.plazoleta.api;

import com.pragma.plazoleta.model.commons.PageResult;
import com.pragma.plazoleta.model.exception.BusinessException;
import com.pragma.plazoleta.model.exception.ForbiddenException;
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
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

// HU-12: GET /api/pedidos?estado= (solo EMPLEADO, paginado). El empleado sale del token.
@SpringBootTest(classes = TestConfig.class, properties = "jwt.secret=" + JwtTestTokens.SECRET)
class ApiRestListOrdersTest {

    private static final String URL = "/api/pedidos";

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

    private RestTestClient.ResponseSpec getAs(String rol, String uri) {
        return RestTestClient.bindTo(mvc).defaultHeader("Authorization", JwtTestTokens.bearer(20, rol)).build()
                .get().uri(uri).exchange();
    }

    private final PageResult<Order> orders = new PageResult<>(List.of(
            Order.builder().id(1L).idCliente(9L).idRestaurante(5L).estado(OrderStatus.EN_PREPARACION).idChef(20L)
                    .fecha(LocalDateTime.of(2026, 12, 15, 12, 0))
                    .platos(List.of(OrderDish.builder().idPlato(10L).cantidad(2).build())).build()),
            0, 10, 1, 1);

    @Test
    void shouldReturnAllOrderFieldsIncludingDishes() {
        when(listOrdersUseCase.execute(20L, OrderStatus.EN_PREPARACION, 0, 10)).thenReturn(orders);

        getAs("EMPLEADO", URL + "?estado=EN_PREPARACION")
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content[0].id").isEqualTo(1)
                .jsonPath("$.content[0].idCliente").isEqualTo(9)
                .jsonPath("$.content[0].idRestaurante").isEqualTo(5)
                .jsonPath("$.content[0].estado").isEqualTo("EN_PREPARACION")
                .jsonPath("$.content[0].fecha").exists()
                .jsonPath("$.content[0].idChef").isEqualTo(20)
                .jsonPath("$.content[0].platos[0].idPlato").isEqualTo(10)
                .jsonPath("$.content[0].platos[0].cantidad").isEqualTo(2)
                .jsonPath("$.totalElements").isEqualTo(1);
    }

    @Test
    void shouldIgnoreRestaurantSentByTheEmployee() {
        when(listOrdersUseCase.execute(20L, OrderStatus.PENDIENTE, 1, 5)).thenReturn(orders);

        getAs("EMPLEADO", URL + "?estado=PENDIENTE&page=1&size=5&idRestaurante=999").expectStatus().isOk();

        verify(listOrdersUseCase).execute(20L, OrderStatus.PENDIENTE, 1, 5);
    }

    @Test
    void shouldReturn400WhenStatusDoesNotExist() {
        getAs("EMPLEADO", URL + "?estado=XYZ")
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.message").isEqualTo("El valor del parámetro estado no es válido");
        verify(listOrdersUseCase, never()).execute(any(), any(), anyInt(), anyInt());
    }

    @Test
    void shouldReturn400WhenStatusIsMissing() {
        when(listOrdersUseCase.execute(20L, null, 0, 10)).thenThrow(new BusinessException("El estado es obligatorio"));

        getAs("EMPLEADO", URL)
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.message").isEqualTo("El estado es obligatorio");
    }

    @Test
    void shouldReturn403WhenEmployeeHasNoRestaurant() {
        when(listOrdersUseCase.execute(20L, OrderStatus.PENDIENTE, 0, 10))
                .thenThrow(new ForbiddenException("El empleado no tiene un restaurante asignado"));

        getAs("EMPLEADO", URL + "?estado=PENDIENTE")
                .expectStatus().isForbidden()
                .expectBody().jsonPath("$.message").isEqualTo("El empleado no tiene un restaurante asignado");
    }

    @Test
    void shouldReturn403WhenUserIsNotEmployee() {
        getAs("CLIENTE", URL + "?estado=PENDIENTE").expectStatus().isForbidden();
        getAs("PROPIETARIO", URL + "?estado=PENDIENTE").expectStatus().isForbidden();
        verify(listOrdersUseCase, never()).execute(any(), any(), anyInt(), anyInt());
    }
}
