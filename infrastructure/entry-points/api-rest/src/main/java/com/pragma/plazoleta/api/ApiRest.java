package com.pragma.plazoleta.api;

import com.pragma.plazoleta.api.dto.*;
import com.pragma.plazoleta.model.commons.PageResult;
import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.efficiency.EfficiencyReport;
import com.pragma.plazoleta.model.employeerestaurant.EmployeeRestaurant;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.OrderDish;
import com.pragma.plazoleta.model.order.OrderStatus;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.usecase.assignorder.AssignOrderUseCase;
import com.pragma.plazoleta.usecase.cancelorder.CancelOrderUseCase;
import com.pragma.plazoleta.usecase.changedishstatus.ChangeDishStatusUseCase;
import com.pragma.plazoleta.usecase.createdish.CreateDishUseCase;
import com.pragma.plazoleta.usecase.createorder.CreateOrderUseCase;
import com.pragma.plazoleta.usecase.createrestaurant.CreateRestaurantUseCase;
import com.pragma.plazoleta.usecase.deliverorder.DeliverOrderUseCase;
import com.pragma.plazoleta.usecase.getrestaurant.GetRestaurantUseCase;
import com.pragma.plazoleta.usecase.listdishes.ListDishesUseCase;
import com.pragma.plazoleta.usecase.listorders.ListOrdersUseCase;
import com.pragma.plazoleta.usecase.listrestaurants.ListRestaurantsUseCase;
import com.pragma.plazoleta.usecase.markorderready.MarkOrderReadyUseCase;
import com.pragma.plazoleta.usecase.orderefficiency.OrderEfficiencyUseCase;
import com.pragma.plazoleta.usecase.registeremployee.RegisterEmployeeUseCase;
import com.pragma.plazoleta.usecase.updatedish.UpdateDishUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping(value = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class ApiRest {

    private static final String EMAIL_CLAIM = "correo";

    private final CreateRestaurantUseCase createRestaurantUseCase;
    private final CreateDishUseCase createDishUseCase;
    private final UpdateDishUseCase updateDishUseCase;
    private final GetRestaurantUseCase getRestaurantUseCase;
    private final RegisterEmployeeUseCase registerEmployeeUseCase;
    private final ChangeDishStatusUseCase changeDishStatusUseCase;
    private final ListRestaurantsUseCase listRestaurantsUseCase;
    private final ListDishesUseCase listDishesUseCase;
    private final CreateOrderUseCase createOrderUseCase;
    private final ListOrdersUseCase listOrdersUseCase;
    private final AssignOrderUseCase assignOrderUseCase;
    private final MarkOrderReadyUseCase markOrderReadyUseCase;
    private final DeliverOrderUseCase deliverOrderUseCase;
    private final CancelOrderUseCase cancelOrderUseCase;
    private final OrderEfficiencyUseCase orderEfficiencyUseCase;


    @PostMapping("/restaurantes")
    public ResponseEntity<RestaurantResponse> createRestaurant(@RequestBody CreateRestaurantRequest request) {
        Restaurant restaurant = Restaurant.builder()
                .nombre(request.nombre())
                .nit(request.nit())
                .direccion(request.direccion())
                .telefono(request.telefono())
                .urlLogo(request.urlLogo())
                .idPropietario(request.idPropietario())
                .build();

        Restaurant saved = createRestaurantUseCase.execute(restaurant);

        return ResponseEntity.status(HttpStatus.CREATED).body(RestaurantResponse.from(saved));
    }


    @PostMapping("/platos")
    public ResponseEntity<DishResponse> createDish(@Valid @RequestBody CreateDishRequest request, @AuthenticationPrincipal Jwt jwt) {
        Dish dish = Dish.builder()
                .nombre(request.nombre())
                .precio(request.precio().intValueExact())
                .descripcion(request.descripcion())
                .urlImagen(request.urlImagen())
                .idCategoria(request.idCategoria())
                .idRestaurante(request.idRestaurante())
                .build();


        Dish saved = createDishUseCase.execute(dish, Long.valueOf(jwt.getSubject()));

        return ResponseEntity.status(HttpStatus.CREATED).body(DishResponse.from(saved));
    }

    @PatchMapping("/platos/{id}")
    public ResponseEntity<DishResponse> updateDish(@PathVariable("id") Long id, @Valid @RequestBody UpdateDishRequest request, @AuthenticationPrincipal Jwt jwt) {

        Dish updated = updateDishUseCase.execute(id, request.precio().intValueExact(), request.descripcion(), Long.valueOf(jwt.getSubject()));

        return ResponseEntity.ok(DishResponse.from(updated));
    }

    @PatchMapping("/platos/{id}/estado")
    public ResponseEntity<DishResponse> changeDishStatus(@PathVariable("id") Long id, @RequestBody ChangeDishStatusRequest request, @AuthenticationPrincipal Jwt jwt) {

        Dish updated = changeDishStatusUseCase.execute(id, request.activo(), Long.valueOf(jwt.getSubject()));

        return ResponseEntity.ok(DishResponse.from(updated));
    }

    @GetMapping("/restaurantes/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurant(@PathVariable("id") Long id) {
        return ResponseEntity.ok(RestaurantResponse.from(getRestaurantUseCase.execute(id)));
    }


    @PostMapping("/restaurantes/{id}/empleados")
    public ResponseEntity<EmployeeRestaurantResponse> registerEmployee(@PathVariable("id") Long id, @RequestBody RegisterEmployeeRequest request, @AuthenticationPrincipal Jwt jwt) {


        EmployeeRestaurant saved = registerEmployeeUseCase.execute(id, request.idEmpleado(), Long.valueOf(jwt.getSubject()));

        return ResponseEntity.status(HttpStatus.CREATED).body(EmployeeRestaurantResponse.from(saved));


    }


    @GetMapping("/restaurantes")
    public ResponseEntity<PageResponse<RestaurantSummaryResponse>> listRestaurants(@RequestParam(name = "page", defaultValue = "0") int page, @RequestParam(name = "size", defaultValue = "10") int size) {


        PageResult<Restaurant> result = listRestaurantsUseCase.execute(page, size);

        return ResponseEntity.ok(PageResponse.from(result, RestaurantSummaryResponse::from));

    }


    @GetMapping("/restaurantes/{id}/platos")
    public ResponseEntity<PageResponse<DishResponse>> listDishes(
            @PathVariable("id") Long id,
            @RequestParam(name = "categoria", required = false) Long categoria,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size
    ) {

        PageResult<Dish> result = listDishesUseCase.execute(id, categoria, page, size);

        return ResponseEntity.ok(PageResponse.from(result, DishResponse::from));

    }


    @GetMapping("/restaurantes/{id}/eficiencia")
    public ResponseEntity<EfficiencyResponse> orderEfficiency(@PathVariable("id") Long id, @AuthenticationPrincipal Jwt jwt) {

        EfficiencyReport report = orderEfficiencyUseCase.execute(id, Long.valueOf(jwt.getSubject()));


        return ResponseEntity.ok(EfficiencyResponse.from(report));
    }


    @PostMapping("/pedidos")
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request, @AuthenticationPrincipal Jwt jwt) {

        List<OrderDish> dishes = request.platos().stream()
                .map(dish -> OrderDish.builder()
                        .idPlato(dish.idPlato())
                        .cantidad(dish.cantidad().intValueExact())
                        .build())
                .toList();


        Order order = Order.builder()
                .idRestaurante(request.idRestaurante())
                .platos(dishes)
                .build();


        Order saved = createOrderUseCase.execute(order, Long.valueOf(jwt.getSubject()), jwt.getClaimAsString(EMAIL_CLAIM));

        return ResponseEntity.status(HttpStatus.CREATED).body(OrderResponse.from(saved));

    }

    @GetMapping("/pedidos")
    public ResponseEntity<PageResponse<OrderResponse>> listOrders(
            @RequestParam(name = "estado", required = false) OrderStatus estado,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @AuthenticationPrincipal Jwt jwt
    ) {
        PageResult<Order> result = listOrdersUseCase.execute(Long.valueOf(jwt.getSubject()), estado, page, size);

        return ResponseEntity.ok(PageResponse.from(result, OrderResponse::from));
    }


    @PatchMapping("/pedidos/{id}/asignar")
    public ResponseEntity<OrderResponse> assignOrder(@PathVariable("id") Long id, @AuthenticationPrincipal Jwt jwt) {

        Order assigned = assignOrderUseCase.execute(id, Long.valueOf(jwt.getSubject()), jwt.getClaimAsString(EMAIL_CLAIM));

        return ResponseEntity.ok(OrderResponse.from(assigned));
    }

    @PatchMapping("/pedidos/{id}/listo")
    public ResponseEntity<OrderResponse> markOrderReady(@PathVariable("id") Long id, @AuthenticationPrincipal Jwt jwt) {

        Order ready = markOrderReadyUseCase.execute(id, Long.valueOf(jwt.getSubject()), jwt.getClaimAsString(EMAIL_CLAIM));

        return ResponseEntity.ok(OrderResponse.from(ready));

    }


    @PatchMapping("/pedidos/{id}/entregar")
    public ResponseEntity<OrderResponse> deliverOrder(@PathVariable("id") Long id, @RequestBody DeliverOrderRequest request, @AuthenticationPrincipal Jwt jwt) {

        Order delivered = deliverOrderUseCase.execute(id, request.pin(), Long.valueOf(jwt.getSubject()), jwt.getClaimAsString(EMAIL_CLAIM));

        return ResponseEntity.ok(OrderResponse.from(delivered));

    }

    @PatchMapping("/pedidos/{id}/cancelar")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable("id") Long id, @AuthenticationPrincipal Jwt jwt) {

        Order cancelled = cancelOrderUseCase.execute(id, Long.valueOf(jwt.getSubject()), jwt.getClaimAsString(EMAIL_CLAIM));

        return ResponseEntity.ok(OrderResponse.from(cancelled));

    }

}
