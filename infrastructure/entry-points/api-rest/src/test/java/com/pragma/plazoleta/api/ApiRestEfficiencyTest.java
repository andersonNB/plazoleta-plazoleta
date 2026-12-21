package com.pragma.plazoleta.api;

import com.pragma.plazoleta.model.efficiency.EfficiencyReport;
import com.pragma.plazoleta.model.efficiency.EmployeeRanking;
import com.pragma.plazoleta.model.efficiency.OrderDuration;
import com.pragma.plazoleta.model.exception.ForbiddenException;
import com.pragma.plazoleta.model.exception.TraceabilityServiceUnavailableException;
import com.pragma.plazoleta.model.exception.NotFoundException;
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

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

// HU-18: GET /api/restaurantes/{id}/eficiencia (solo PROPIETARIO). El propietario sale del token.
@SpringBootTest(classes = TestConfig.class, properties = "jwt.secret=" + JwtTestTokens.SECRET)
class ApiRestEfficiencyTest {

    private static final String URL = "/api/restaurantes/5/eficiencia";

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

    private RestTestClient.ResponseSpec getAs(String rol) {
        return RestTestClient.bindTo(mvc).defaultHeader("Authorization", JwtTestTokens.bearer(7, rol)).build()
                .get().uri(URL).exchange();
    }

    @Test
    void shouldReturnOrdersAndRankingInSeconds() {
        LocalDateTime noon = LocalDateTime.of(2026, 12, 20, 12, 0);
        when(orderEfficiencyUseCase.execute(5L, 7L)).thenReturn(new EfficiencyReport(
                List.of(new OrderDuration(1L, 20L, "20@correo.com", noon, noon.plusMinutes(30), Duration.ofMinutes(30))),
                List.of(new EmployeeRanking(20L, "20@correo.com", 1, Duration.ofMinutes(30)))));

        getAs("PROPIETARIO")
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.pedidos[0].idPedido").isEqualTo(1)
                .jsonPath("$.pedidos[0].duracionSegundos").isEqualTo(1800)
                .jsonPath("$.pedidos[0].inicio").isEqualTo("2026-12-20T12:00:00")
                .jsonPath("$.ranking[0].idEmpleado").isEqualTo(20)
                .jsonPath("$.ranking[0].pedidos").isEqualTo(1)
                .jsonPath("$.ranking[0].promedioSegundos").isEqualTo(1800);
    }

    @Test
    void shouldReturn403WhenRestaurantBelongsToAnotherOwner() {
        when(orderEfficiencyUseCase.execute(5L, 7L)).thenThrow(new ForbiddenException("No eres el propietario de este restaurante"));

        getAs("PROPIETARIO")
                .expectStatus().isForbidden()
                .expectBody().jsonPath("$.message").isEqualTo("No eres el propietario de este restaurante");
    }

    @Test
    void shouldReturn503WhenTraceabilityIsDown() {
        when(orderEfficiencyUseCase.execute(5L, 7L))
                .thenThrow(new TraceabilityServiceUnavailableException("No se pudo consultar la trazabilidad, intenta de nuevo"));

        getAs("PROPIETARIO")
                .expectStatus().isEqualTo(503)
                .expectBody().jsonPath("$.message").isEqualTo("No se pudo consultar la trazabilidad, intenta de nuevo");
    }

    @Test
    void shouldReturn404WhenRestaurantDoesNotExist() {
        when(orderEfficiencyUseCase.execute(5L, 7L)).thenThrow(new NotFoundException("El restaurante no existe"));

        getAs("PROPIETARIO").expectStatus().isNotFound();
    }

    @Test
    void shouldReturn403WhenUserIsNotOwner() {
        getAs("CLIENTE").expectStatus().isForbidden();
        getAs("EMPLEADO").expectStatus().isForbidden();
        verify(orderEfficiencyUseCase, never()).execute(any(), any());
    }
}
