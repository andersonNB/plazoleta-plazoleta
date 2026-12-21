package com.pragma.plazoleta.api;

import com.pragma.plazoleta.model.commons.PageResult;
import com.pragma.plazoleta.model.exception.BusinessException;
import com.pragma.plazoleta.model.restaurant.Restaurant;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

// HU-9: GET /api/restaurantes (solo CLIENTE, paginado, solo nombre y urlLogo).
@SpringBootTest(classes = TestConfig.class, properties = "jwt.secret=" + JwtTestTokens.SECRET)
class ApiRestListRestaurantsTest {

    private static final String URL = "/api/restaurantes";

    @Autowired
    private WebApplicationContext context;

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
    // ApiRest los necesita para arrancar.
    @MockitoBean
    private CreateRestaurantUseCase createRestaurantUseCase;
    @MockitoBean
    private GetRestaurantUseCase getRestaurantUseCase;
    @MockitoBean
    private RegisterEmployeeUseCase registerEmployeeUseCase;
    @MockitoBean
    private CreateDishUseCase createDishUseCase;
    @MockitoBean
    private UpdateDishUseCase updateDishUseCase;
    @MockitoBean
    private ChangeDishStatusUseCase changeDishStatusUseCase;

    private MockMvc mvc;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    private RestTestClient.ResponseSpec getAs(String rol, String uri) {
        return RestTestClient.bindTo(mvc).defaultHeader("Authorization", JwtTestTokens.bearer(9, rol)).build()
                .get().uri(uri).exchange();
    }

    @Test
    void shouldListRestaurantsOnlyWithNameAndLogo() {
        when(listRestaurantsUseCase.execute(0, 2)).thenReturn(new PageResult<>(List.of(
                Restaurant.builder().id(1L).nombre("Alfa").urlLogo("https://a.png").nit("900").idPropietario(7L).build(),
                Restaurant.builder().id(2L).nombre("Media").urlLogo("https://m.png").nit("901").idPropietario(7L).build()),
                0, 2, 3, 2));

        getAs("CLIENTE", URL + "?page=0&size=2")
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content.length()").isEqualTo(2)
                .jsonPath("$.content[0].nombre").isEqualTo("Alfa")
                .jsonPath("$.content[0].urlLogo").isEqualTo("https://a.png")
                // Solo 2 campos por restaurante: no se exponen id, NIT ni propietario.
                .jsonPath("$.content[0].length()").isEqualTo(2)
                .jsonPath("$.totalElements").isEqualTo(3)
                .jsonPath("$.totalPages").isEqualTo(2);
    }

    @Test
    void shouldUseDefaultPaginationAndReturnEmptyListWhenThereAreNoRestaurants() {
        when(listRestaurantsUseCase.execute(0, 10)).thenReturn(new PageResult<>(List.of(), 0, 10, 0, 0));

        getAs("CLIENTE", URL)
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content.length()").isEqualTo(0)
                .jsonPath("$.totalElements").isEqualTo(0);
    }

    @Test
    void shouldReturn400WhenSizeIsZero() {
        when(listRestaurantsUseCase.execute(0, 0))
                .thenThrow(new BusinessException("La página debe ser mayor o igual a 0 y el tamaño mayor a 0"));

        getAs("CLIENTE", URL + "?page=0&size=0").expectStatus().isBadRequest();
    }

    @Test
    void shouldReturn403WhenUserIsNotClient() {
        getAs("PROPIETARIO", URL).expectStatus().isForbidden();
        verify(listRestaurantsUseCase, never()).execute(anyInt(), anyInt());
    }

    @Test
    void shouldReturn401WithoutToken() {
        RestTestClient.bindTo(mvc).build().get().uri(URL).exchange().expectStatus().isUnauthorized();
    }
}
