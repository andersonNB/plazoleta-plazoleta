package com.pragma.plazoleta.usecase.updatedish;

import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.model.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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

// HU-4: R1 (solo precio y descripción), R2 (el plato existe).
@ExtendWith(MockitoExtension.class)
class UpdateDishUseCaseTest {

    @Mock
    private DishRepository dishRepository;

    @InjectMocks
    private UpdateDishUseCase useCase;

    @Test
    void shouldChangeOnlyPriceAndDescription() {
        Dish existing = Dish.builder().id(10L).nombre("Bandeja").precio(25000).descripcion("Típica")
                .urlImagen("https://img.png").idCategoria(2L).idRestaurante(5L).activo(true).build();
        when(dishRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(dishRepository.save(any(Dish.class))).thenAnswer(inv -> inv.getArgument(0));

        useCase.execute(10L, 30000, "Nueva");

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

        NotFoundException ex = assertThrows(NotFoundException.class, () -> useCase.execute(99L, 30000, "Nueva"));

        assertEquals("El plato no existe", ex.getMessage());
        verify(dishRepository, never()).save(any());
    }
}
