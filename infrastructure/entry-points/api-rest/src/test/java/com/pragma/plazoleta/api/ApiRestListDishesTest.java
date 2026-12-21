package com.pragma.plazoleta.api;

import com.pragma.plazoleta.model.commons.PageResult;
import com.pragma.plazoleta.model.dish.Dish;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

// HU-10: GET /api/restaurantes/{id}/platos (solo CLIENTE, paginado, categoría opcional).
@SpringBootTest(classes = TestConfig.class, properties = "jwt.secret=" + JwtTestTokens.SECRET)
class ApiRestListDishesTest {

    private static final String URL = "/api/restaurantes/5/platos";

    @Autowired
    private WebApplicationContext context;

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
    private ListRestaurantsUseCase listRestaurantsUseCase;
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

    private final PageResult<Dish> menu = new PageResult<>(List.of(
            Dish.builder().id(10L).nombre("Bandeja").precio(25000).idCategoria(2L).idRestaurante(5L).activo(true).build()),
            0, 10, 1, 1);

    @Test
    void shouldListAllCategoriesWhenFilterIsMissing() {
        // Sin "categoria" en la URL, al caso de uso le llega null.
        when(listDishesUseCase.execute(5L, null, 0, 10)).thenReturn(menu);

        getAs("CLIENTE", URL)
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.content[0].nombre").isEqualTo("Bandeja")
                .jsonPath("$.content[0].precio").isEqualTo(25000)
                .jsonPath("$.totalElements").isEqualTo(1);
    }

    @Test
    void shouldPassCategoryAndPaginationToUseCase() {
        when(listDishesUseCase.execute(5L, 2L, 1, 5)).thenReturn(menu);

        getAs("CLIENTE", URL + "?categoria=2&page=1&size=5").expectStatus().isOk();

        verify(listDishesUseCase).execute(5L, 2L, 1, 5);
    }

    @Test
    void shouldReturn404WhenRestaurantDoesNotExist() {
        when(listDishesUseCase.execute(5L, null, 0, 10)).thenThrow(new NotFoundException("El restaurante no existe"));

        getAs("CLIENTE", URL)
                .expectStatus().isNotFound()
                .expectBody().jsonPath("$.message").isEqualTo("El restaurante no existe");
    }

    @Test
    void shouldReturn403WhenUserIsNotClient() {
        getAs("PROPIETARIO", URL).expectStatus().isForbidden();
        verify(listDishesUseCase, never()).execute(any(), any(), anyInt(), anyInt());
    }
}
