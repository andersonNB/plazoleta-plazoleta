package com.pragma.plazoleta.api;

import com.pragma.plazoleta.api.dto.CreateRestaurantRequest;
import com.pragma.plazoleta.api.dto.RestaurantResponse;
import com.pragma.plazoleta.model.restaurant.Restaurant;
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

}
