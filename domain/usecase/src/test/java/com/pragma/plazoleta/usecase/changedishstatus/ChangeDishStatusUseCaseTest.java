package com.pragma.plazoleta.usecase.changedishstatus;

import com.pragma.plazoleta.model.exception.BusinessException;
import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.model.exception.ForbiddenException;
import com.pragma.plazoleta.model.exception.NotFoundException;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// HU-7: borrado lógico. El plato no se borra, solo cambia "activo". Solo el dueño del restaurante.
@ExtendWith(MockitoExtension.class)
class ChangeDishStatusUseCaseTest {

    @Mock
    private DishRepository dishRepository;
    @Mock
    private RestaurantRepository restaurantRepository;

    @InjectMocks
    private ChangeDishStatusUseCase useCase;

    private void dishOfRestaurantOwnedBy7() {
        when(dishRepository.findById(10L)).thenReturn(Optional.of(
                Dish.builder().id(10L).nombre("Bandeja").precio(25000).idRestaurante(5L).activo(true).build()));
        when(restaurantRepository.findById(5L))
                .thenReturn(Optional.of(Restaurant.builder().id(5L).idPropietario(7L).build()));
    }

    @Test
    void shouldDeactivateOwnDishKeepingTheRest() {
        dishOfRestaurantOwnedBy7();
        when(dishRepository.save(any(Dish.class))).thenAnswer(inv -> inv.getArgument(0));

        useCase.execute(10L, false, 7L);

        ArgumentCaptor<Dish> captor = ArgumentCaptor.forClass(Dish.class);
        verify(dishRepository).save(captor.capture());
        assertFalse(captor.getValue().getActivo());
        assertEquals(10L, captor.getValue().getId());          // UPDATE, no INSERT
        assertEquals("Bandeja", captor.getValue().getNombre());
    }

    @Test
    void shouldThrowForbiddenWhenDishIsFromAnotherOwner() {
        dishOfRestaurantOwnedBy7();

        assertThrows(ForbiddenException.class, () -> useCase.execute(10L, false, 8L));
        verify(dishRepository, never()).save(any());
    }

    @Test
    void shouldThrowNotFoundWhenDishDoesNotExist() {
        when(dishRepository.findById(99L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> useCase.execute(99L, false, 7L));
        assertEquals("El plato no existe", ex.getMessage());
        verify(dishRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenStatusIsNull() {
        // Sin estado no se consulta ni se guarda nada.
        assertThrows(BusinessException.class, () -> useCase.execute(10L, null, 7L));
        verifyNoInteractions(dishRepository, restaurantRepository);
    }
}
