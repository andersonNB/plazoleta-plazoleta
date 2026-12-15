package com.pragma.plazoleta.usecase.updatedish;

import com.pragma.plazoleta.model.exception.BusinessException;
import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.model.exception.ForbiddenException;
import com.pragma.plazoleta.model.exception.NotFoundException;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// HU-4: R1 (solo precio y descripción), R2 (el plato existe). HU-5: solo el dueño del restaurante lo modifica.
@ExtendWith(MockitoExtension.class)
class UpdateDishUseCaseTest {

    @Mock
    private DishRepository dishRepository;

    @Mock
    private RestaurantRepository restaurantRepository;

    @InjectMocks
    private UpdateDishUseCase useCase;

    @Test
    void shouldChangeOnlyPriceAndDescription() {
        Dish existing = Dish.builder().id(10L).nombre("Bandeja").precio(25000).descripcion("Típica")
                .urlImagen("https://img.png").idCategoria(2L).idRestaurante(5L).activo(true).build();
        when(dishRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(restaurantRepository.findById(5L)).thenReturn(Optional.of(Restaurant.builder().id(5L).idPropietario(7L).build()));
        when(dishRepository.save(any(Dish.class))).thenAnswer(inv -> inv.getArgument(0));

        useCase.execute(10L, 30000, "Nueva", 7L);

        // Lo que se mandó a guardar: 2 campos cambian, el resto queda igual que en la BD.
        ArgumentCaptor<Dish> captor = ArgumentCaptor.forClass(Dish.class);
        verify(dishRepository).save(captor.capture());
        Dish saved = captor.getValue();
        assertEquals(30000, saved.getPrecio());
        assertEquals("Nueva", saved.getDescripcion());
        assertEquals(10L, saved.getId());           // con id => UPDATE, no INSERT
        assertEquals("Bandeja", saved.getNombre());
        assertEquals("https://img.png", saved.getUrlImagen());
        assertEquals(2L, saved.getIdCategoria());
        assertEquals(5L, saved.getIdRestaurante());
        assertTrue(saved.getActivo());
    }

    @Test
    void shouldThrowNotFoundWhenDishDoesNotExist() {
        when(dishRepository.findById(99L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> useCase.execute(99L, 30000, "Nueva", 7L));

        assertEquals("El plato no existe", ex.getMessage());
        verify(dishRepository, never()).save(any());
    }

    @Test
    void shouldThrowForbiddenWhenUserIsNotOwnerOfTheRestaurant() {
        Dish existing = Dish.builder().id(10L).idRestaurante(5L).build();
        when(dishRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(restaurantRepository.findById(5L)).thenReturn(Optional.of(Restaurant.builder().id(5L).idPropietario(7L).build()));

        ForbiddenException ex = assertThrows(ForbiddenException.class, () -> useCase.execute(10L, 30000, "Nueva", 8L));

        assertEquals("No eres el propietario de este restaurante", ex.getMessage());
        verify(dishRepository, never()).save(any());
    }

    // Corre una vez por valor: null, 0 y negativo.
    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {0, -1})
    void shouldThrowAndNotSaveWhenNewPriceIsNotPositive(Integer price) {
        // HU-4 c3: un plato válido no puede quedar con precio inválido al modificarlo.
        Dish existing = Dish.builder().id(10L).precio(25000).idRestaurante(5L).build();
        when(dishRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(restaurantRepository.findById(5L)).thenReturn(Optional.of(Restaurant.builder().id(5L).idPropietario(7L).build()));

        BusinessException ex = assertThrows(BusinessException.class, () -> useCase.execute(10L, price, "Nueva", 7L));

        assertEquals("El precio debe ser mayor que 0", ex.getMessage());
        verify(dishRepository, never()).save(any());
    }

    @Test
    void shouldThrowNotFoundWhenRestaurantOfTheDishDoesNotExist() {
        when(dishRepository.findById(10L)).thenReturn(Optional.of(Dish.builder().id(10L).idRestaurante(5L).build()));
        when(restaurantRepository.findById(5L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> useCase.execute(10L, 30000, "Nueva", 7L));

        assertEquals("El restaurante no existe", ex.getMessage());
        verify(dishRepository, never()).save(any());
    }

    @Test
    void shouldThrowAndNotSaveWhenNewDescriptionIsBlank() {
        when(dishRepository.findById(10L)).thenReturn(Optional.of(Dish.builder().id(10L).precio(25000).idRestaurante(5L).build()));
        when(restaurantRepository.findById(5L)).thenReturn(Optional.of(Restaurant.builder().id(5L).idPropietario(7L).build()));

        BusinessException ex = assertThrows(BusinessException.class, () -> useCase.execute(10L, 30000, " ", 7L));

        assertEquals("La descripción es obligatoria", ex.getMessage());
        verify(dishRepository, never()).save(any());
    }
}
