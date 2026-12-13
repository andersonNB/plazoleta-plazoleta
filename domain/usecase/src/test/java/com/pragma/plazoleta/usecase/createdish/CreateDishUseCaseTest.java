package com.pragma.plazoleta.usecase.createdish;

import com.pragma.plazoleta.model.exception.BusinessException;
import com.pragma.plazoleta.model.category.Category;
import com.pragma.plazoleta.model.category.gateways.CategoryRepository;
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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

// Prueba solo la lógica de negocio: R3 (restaurante existe), R6 (categoría existe), R4 (activo = true),
// HU-5: solo el dueño del restaurante (idPropietario == id del token) crea platos.
@ExtendWith(MockitoExtension.class)
class CreateDishUseCaseTest {

    @Mock
    private DishRepository dishRepository;
    @Mock
    private RestaurantRepository restaurantRepository;
    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CreateDishUseCase useCase;

    private static final Long OWNER = 7L;

    private Dish dish(Boolean activo) {
        return Dish.builder().nombre("Bandeja").precio(25000).descripcion("Típica")
                .urlImagen("https://img.png").idCategoria(2L).idRestaurante(5L).activo(activo).build();
    }

    @Test
    void shouldSaveDishAlwaysActiveEvenIfItArrivesFalse() {
        when(restaurantRepository.findById(5L)).thenReturn(Optional.of(Restaurant.builder().id(5L).idPropietario(OWNER).build()));
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(Category.builder().id(2L).build()));
        when(dishRepository.save(any(Dish.class)))
                .thenAnswer(inv -> ((Dish) inv.getArgument(0)).toBuilder().id(10L).build());

        Dish saved = useCase.execute(dish(false), OWNER);

        // Captura lo que se mandó a guardar: debe ir con activo = true (R4), aunque llegó false.
        ArgumentCaptor<Dish> captor = ArgumentCaptor.forClass(Dish.class);
        verify(dishRepository).save(captor.capture());
        assertTrue(captor.getValue().getActivo());
        // Devuelve lo que guardó el repositorio (con id).
        assertEquals(10L, saved.getId());
        assertEquals(25000, saved.getPrecio());
    }

    @Test
    void shouldSaveDishActiveWhenActivoIsNull() {
        when(restaurantRepository.findById(5L)).thenReturn(Optional.of(Restaurant.builder().id(5L).idPropietario(OWNER).build()));
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(Category.builder().id(2L).build()));
        when(dishRepository.save(any(Dish.class))).thenAnswer(inv -> inv.getArgument(0));

        assertTrue(useCase.execute(dish(null), OWNER).getActivo());
    }

    @Test
    void shouldThrowNotFoundWhenRestaurantDoesNotExist() {
        when(restaurantRepository.findById(5L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> useCase.execute(dish(true), OWNER));

        assertEquals("El restaurante no existe", ex.getMessage());
        // Corta antes: ni consulta la categoría ni guarda.
        verifyNoInteractions(categoryRepository);
        verify(dishRepository, never()).save(any());
    }

    @Test
    void shouldThrowNotFoundWhenCategoryDoesNotExist() {
        when(restaurantRepository.findById(5L)).thenReturn(Optional.of(Restaurant.builder().id(5L).idPropietario(OWNER).build()));
        when(categoryRepository.findById(2L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> useCase.execute(dish(true), OWNER));

        assertEquals("La categoría no existe", ex.getMessage());
        verify(dishRepository, never()).save(any());
    }

    @Test
    void shouldThrowForbiddenWhenUserIsNotOwnerOfTheRestaurant() {
        // El restaurante 5 es del usuario 7; quien llama es el 8.
        when(restaurantRepository.findById(5L)).thenReturn(Optional.of(Restaurant.builder().id(5L).idPropietario(OWNER).build()));

        ForbiddenException ex = assertThrows(ForbiddenException.class, () -> useCase.execute(dish(true), 8L));

        assertEquals("No eres el propietario de este restaurante", ex.getMessage());
        verifyNoInteractions(categoryRepository);
        verify(dishRepository, never()).save(any());
    }

    // El mismo test corre una vez por valor (como test.each en Jest): null, 0 y negativo.
    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {0, -1})
    void shouldThrowAndNotSaveWhenPriceIsNotPositive(Integer price) {
        // HU-3 c3: el dominio protege la regla aunque el dato no llegue por el DTO.
        Dish invalid = dish(true).toBuilder().precio(price).build();

        BusinessException ex = assertThrows(BusinessException.class, () -> useCase.execute(invalid, OWNER));

        assertEquals("El precio debe ser mayor que 0", ex.getMessage());
        verifyNoInteractions(restaurantRepository, categoryRepository, dishRepository);
    }

    @Test
    void shouldAcceptMinimumPrice() {
        // Caso borde: 1 es el primer precio válido. Detecta si alguien cambia "> 0" por "> 1".
        when(restaurantRepository.findById(5L)).thenReturn(Optional.of(Restaurant.builder().id(5L).idPropietario(OWNER).build()));
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(Category.builder().id(2L).build()));
        when(dishRepository.save(any(Dish.class))).thenAnswer(inv -> inv.getArgument(0));

        assertEquals(1, useCase.execute(dish(true).toBuilder().precio(1).build(), OWNER).getPrecio());
    }
}
