package com.pragma.plazoleta.api;

import com.pragma.plazoleta.api.dto.CreateDishRequest;
import com.pragma.plazoleta.api.dto.CreateRestaurantRequest;
import com.pragma.plazoleta.api.dto.DishResponse;
import com.pragma.plazoleta.api.dto.RestaurantResponse;
import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.usecase.createdish.CreateDishUseCase;
import com.pragma.plazoleta.usecase.createrestaurant.CreateRestaurantUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping(value = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class ApiRest {


    private final CreateRestaurantUseCase createRestaurantUseCase;
    private final CreateDishUseCase createDishUseCase;


    @PostMapping("/restaurantes")
    public ResponseEntity<RestaurantResponse> createRestaurant(@Valid @RequestBody CreateRestaurantRequest request) {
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
    public ResponseEntity<DishResponse> createDish(@Valid @RequestBody CreateDishRequest request) {
        Dish dish = Dish.builder()
                .nombre(request.nombre())
                .precio(request.precio().intValueExact())
                .descripcion(request.descripcion())
                .urlImagen(request.urlImagen())
                .idCategoria(request.idCategoria())
                .idRestaurante(request.idRestaurante())
                .build();


        Dish saved = createDishUseCase.execute(dish);

        return ResponseEntity.status(HttpStatus.CREATED).body(DishResponse.from(saved));
    }

}
