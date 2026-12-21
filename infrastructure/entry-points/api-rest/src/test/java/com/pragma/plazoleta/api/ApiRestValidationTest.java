package com.pragma.plazoleta.api;

import com.pragma.plazoleta.model.traceability.gateways.TraceabilityGateway;
import com.pragma.plazoleta.model.category.Category;
import com.pragma.plazoleta.model.category.gateways.CategoryRepository;
import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.model.employeerestaurant.EmployeeRestaurant;
import com.pragma.plazoleta.model.employeerestaurant.gateways.EmployeeRestaurantRepository;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.gateways.OrderRepository;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.notification.gateways.NotificationGateway;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import com.pragma.plazoleta.model.user.User;
import com.pragma.plazoleta.model.user.gateways.UserGateway;
import com.pragma.plazoleta.usecase.assignorder.AssignOrderUseCase;
import com.pragma.plazoleta.usecase.changedishstatus.ChangeDishStatusUseCase;
import com.pragma.plazoleta.usecase.createdish.CreateDishUseCase;
import com.pragma.plazoleta.usecase.createorder.CreateOrderUseCase;
import com.pragma.plazoleta.usecase.deliverorder.DeliverOrderUseCase;
import com.pragma.plazoleta.usecase.cancelorder.CancelOrderUseCase;
import com.pragma.plazoleta.usecase.orderefficiency.OrderEfficiencyUseCase;
import com.pragma.plazoleta.usecase.createrestaurant.CreateRestaurantUseCase;
import com.pragma.plazoleta.usecase.getrestaurant.GetRestaurantUseCase;
import com.pragma.plazoleta.usecase.listdishes.ListDishesUseCase;
import com.pragma.plazoleta.usecase.listorders.ListOrdersUseCase;
import com.pragma.plazoleta.usecase.listrestaurants.ListRestaurantsUseCase;
import com.pragma.plazoleta.usecase.markorderready.MarkOrderReadyUseCase;
import com.pragma.plazoleta.usecase.registeremployee.RegisterEmployeeUseCase;
import com.pragma.plazoleta.usecase.updatedish.UpdateDishUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

// Validaciones de punta a punta: controller, DTO, caso de uso y modelo REALES; solo los gateways son mocks.
// Comprueba que cada dato inválido termine en 400 con su mensaje, sin importar en qué capa se valide.
@SpringBootTest(classes = {TestConfig.class, CreateRestaurantUseCase.class, CreateDishUseCase.class, UpdateDishUseCase.class,
        ChangeDishStatusUseCase.class, GetRestaurantUseCase.class, RegisterEmployeeUseCase.class, ListRestaurantsUseCase.class,
        ListDishesUseCase.class, CreateOrderUseCase.class,
        ListOrdersUseCase.class, AssignOrderUseCase.class, MarkOrderReadyUseCase.class, DeliverOrderUseCase.class, CancelOrderUseCase.class, OrderEfficiencyUseCase.class}, properties = "jwt.secret=" + JwtTestTokens.SECRET)
class ApiRestValidationTest {

    private static final String RESTAURANT = "{'nombre':'Sabor 21','nit':'900123456','direccion':'Calle 1','telefono':'+573005698325','urlLogo':'https://logo.png','idPropietario':7}";
    private static final String DISH = "{'nombre':'Bandeja','precio':25000,'descripcion':'Típica','urlImagen':'https://img.png','idCategoria':2,'idRestaurante':5}";
    private static final String UPDATE = "{'precio':30000,'descripcion':'Nueva'}";
    private static final String ORDER = "{'idRestaurante':5,'platos':[{'idPlato':10,'cantidad':2}]}";

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private RestaurantRepository restaurantRepository;
    @MockitoBean
    private DishRepository dishRepository;
    @MockitoBean
    private CategoryRepository categoryRepository;
    @MockitoBean
    private OrderRepository orderRepository;
    @MockitoBean
    private EmployeeRestaurantRepository employeeRestaurantRepository;
    @MockitoBean
    private NotificationGateway notificationGateway;
    @MockitoBean
    private UserGateway userGateway;
    @MockitoBean
    private TraceabilityGateway traceabilityGateway;

    private MockMvc mvc;

    // Todo lo demás es válido: si algo falla, es por el dato que cambia cada caso.
    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        Dish dish = Dish.builder().id(10L).nombre("Bandeja").precio(25000).idRestaurante(5L).activo(true).build();
        when(restaurantRepository.findById(anyLong())).thenReturn(Optional.of(Restaurant.builder().id(5L).idPropietario(7L).build()));
        when(categoryRepository.findById(anyLong())).thenReturn(Optional.of(new Category()));
        when(dishRepository.findById(anyLong())).thenReturn(Optional.of(dish));
        when(dishRepository.findAllByIds(any())).thenReturn(List.of(dish));
        when(userGateway.findById(anyLong())).thenReturn(Optional.of(User.builder().rol("PROPIETARIO").build()));
        when(restaurantRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(dishRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(employeeRestaurantRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    private RestTestClient.ResponseSpec send(String method, String uri, String rol, String json) {
        return RestTestClient.bindTo(mvc).defaultHeader("Authorization", JwtTestTokens.bearer(7, rol)).build()
                .method(org.springframework.http.HttpMethod.valueOf(method)).uri(uri)
                .contentType(MediaType.APPLICATION_JSON).body(json.replace('\'', '"')).exchange();
    }

    private void expect400(RestTestClient.ResponseSpec response, String message) {
        response.expectStatus().isBadRequest().expectBody().jsonPath("$.message").isEqualTo(message);
    }

    // Cada fila: texto a buscar en el JSON válido ; reemplazo ; mensaje esperado. {} = reemplazo vacío.
    @ParameterizedTest
    @CsvSource(delimiter = ';', quoteCharacter = '`', value = {
            "'nombre':'Sabor 21' ; 'nombre':null ; El nombre es obligatorio",
            "'nombre':'Sabor 21' ; 'nombre':'  ' ; El nombre es obligatorio",
            "'nombre':'Sabor 21' ; 'nombre':'21' ; El nombre no puede ser solo números",
            "'nit':'900123456' ; 'nit':null ; El NIT es obligatorio",
            "'nit':'900123456' ; 'nit':'900ABC' ; El NIT debe ser numérico",
            "'direccion':'Calle 1' ; 'direccion':'' ; La dirección es obligatoria",
            "'telefono':'+573005698325' ; 'telefono':null ; El teléfono es obligatorio",
            "'telefono':'+573005698325' ; 'telefono':'+5730056983251' ; El teléfono debe tener máximo 13 caracteres y puede iniciar con +",
            "'telefono':'+573005698325' ; 'telefono':'300-569' ; El teléfono debe tener máximo 13 caracteres y puede iniciar con +",
            "'urlLogo':'https://logo.png' ; 'urlLogo':null ; La URL del logo es obligatoria",
            "'idPropietario':7 ; 'idPropietario':null ; El id del propietario es obligatorio"})
    void shouldReject400InvalidRestaurant(String field, String replacement, String message) {
        expect400(send("POST", "/api/restaurantes", "ADMINISTRADOR", RESTAURANT.replace(field, replacement)), message);
        verify(restaurantRepository, never()).save(any(Restaurant.class));
    }

    @ParameterizedTest
    @CsvSource(delimiter = ';', quoteCharacter = '`', value = {
            "'nombre':'Bandeja' ; 'nombre':null ; El nombre es obligatorio",
            "'precio':25000 ; 'precio':null ; El precio es obligatorio",
            "'precio':25000 ; 'precio':0 ; El precio debe ser mayor que 0",
            "'precio':25000 ; 'precio':-500 ; El precio debe ser mayor que 0",
            "'precio':25000 ; 'precio':1500.5 ; El precio debe ser un número entero",
            "'precio':25000 ; 'precio':9999999999 ; El precio debe ser un número entero",
            "'descripcion':'Típica' ; 'descripcion':'' ; La descripción es obligatoria",
            "'urlImagen':'https://img.png' ; 'urlImagen':null ; La URL de la imagen es obligatoria",
            "'idCategoria':2 ; 'idCategoria':null ; La categoría es obligatoria",
            "'idRestaurante':5 ; 'idRestaurante':null ; El restaurante es obligatorio"})
    void shouldReject400InvalidDish(String field, String replacement, String message) {
        expect400(send("POST", "/api/platos", "PROPIETARIO", DISH.replace(field, replacement)), message);
        verify(dishRepository, never()).save(any(Dish.class));
    }

    @ParameterizedTest
    @CsvSource(delimiter = ';', quoteCharacter = '`', value = {
            "'precio':30000 ; 'precio':null ; El precio es obligatorio",
            "'precio':30000 ; 'precio':0 ; El precio debe ser mayor que 0",
            "'precio':30000 ; 'precio':1.5 ; El precio debe ser un número entero",
            "'descripcion':'Nueva' ; 'descripcion':' ' ; La descripción es obligatoria"})
    void shouldReject400InvalidDishUpdate(String field, String replacement, String message) {
        expect400(send("PATCH", "/api/platos/10", "PROPIETARIO", UPDATE.replace(field, replacement)), message);
        verify(dishRepository, never()).save(any(Dish.class));
    }

    @ParameterizedTest
    @CsvSource(delimiter = ';', quoteCharacter = '`', value = {
            "'idRestaurante':5 ; 'idRestaurante':null ; El restaurante es obligatorio",
            "[{'idPlato':10,'cantidad':2}] ; null ; El pedido debe tener al menos un plato",
            "[{'idPlato':10,'cantidad':2}] ; [] ; El pedido debe tener al menos un plato",
            "[{'idPlato':10,'cantidad':2}] ; [null] ; El plato del pedido no puede estar vacío",
            "'idPlato':10 ; 'idPlato':null ; El id del plato es obligatorio",
            "'cantidad':2 ; 'cantidad':null ; La cantidad es obligatoria",
            "'cantidad':2 ; 'cantidad':0 ; La cantidad debe ser mayor que 0",
            "'cantidad':2 ; 'cantidad':-1 ; La cantidad debe ser mayor que 0",
            "'cantidad':2 ; 'cantidad':2.5 ; La cantidad debe ser un número entero"})
    void shouldReject400InvalidOrder(String field, String replacement, String message) {
        expect400(send("POST", "/api/pedidos", "CLIENTE", ORDER.replace(field, replacement)), message);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void shouldReject400WhenStatusOrEmployeeIsMissing() {
        expect400(send("PATCH", "/api/platos/10/estado", "PROPIETARIO", "{}"), "El estado es obligatorio");
        expect400(send("POST", "/api/restaurantes/5/empleados", "PROPIETARIO", "{}"), "El id del empleado es obligatorio");
        verify(dishRepository, never()).save(any(Dish.class));
        verify(employeeRestaurantRepository, never()).save(any(EmployeeRestaurant.class));
    }

    @Test
    void shouldAcceptValidRequests() {
        send("POST", "/api/restaurantes", "ADMINISTRADOR", RESTAURANT).expectStatus().isCreated();
        send("POST", "/api/restaurantes", "ADMINISTRADOR", RESTAURANT.replace("+573005698325", "3005698325")).expectStatus().isCreated();
        send("POST", "/api/platos", "PROPIETARIO", DISH).expectStatus().isCreated();
        send("PATCH", "/api/platos/10", "PROPIETARIO", UPDATE).expectStatus().isOk();
        send("PATCH", "/api/platos/10/estado", "PROPIETARIO", "{'activo':false}").expectStatus().isOk();
        send("POST", "/api/restaurantes/5/empleados", "PROPIETARIO", "{'idEmpleado':20}").expectStatus().isCreated();
        send("POST", "/api/pedidos", "CLIENTE", ORDER).expectStatus().isCreated();
    }
}
