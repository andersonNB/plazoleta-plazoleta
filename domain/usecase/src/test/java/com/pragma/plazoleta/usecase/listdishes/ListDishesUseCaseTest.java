package com.pragma.plazoleta.usecase.listdishes;

import com.pragma.plazoleta.model.commons.PageResult;
import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.model.exception.BusinessException;
import com.pragma.plazoleta.model.exception.NotFoundException;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// HU-10: menú de un restaurante. Valida page/size y que el restaurante exista; la categoría es opcional (null).
@ExtendWith(MockitoExtension.class)
class ListDishesUseCaseTest {

    @Mock
    private DishRepository dishRepository;
    @Mock
    private RestaurantRepository restaurantRepository;

    @InjectMocks
    private ListDishesUseCase useCase;

    private final PageResult<Dish> page = new PageResult<>(List.of(Dish.builder().nombre("Bandeja").build()), 0, 10, 1, 1);

    @Test
    void shouldPassCategoryWhenItArrives() {
        when(restaurantRepository.findById(5L)).thenReturn(Optional.of(Restaurant.builder().id(5L).build()));
        when(dishRepository.findActiveByRestaurant(5L, 2L, 0, 10)).thenReturn(page);

        assertSame(page, useCase.execute(5L, 2L, 0, 10));
    }

    @Test
    void shouldPassNullCategoryWhenFilterIsNotUsed() {
        when(restaurantRepository.findById(5L)).thenReturn(Optional.of(Restaurant.builder().id(5L).build()));
        when(dishRepository.findActiveByRestaurant(5L, null, 0, 10)).thenReturn(page);

        assertSame(page, useCase.execute(5L, null, 0, 10));
    }

    @Test
    void shouldThrowNotFoundWhenRestaurantDoesNotExist() {
        when(restaurantRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> useCase.execute(99L, null, 0, 10));
        verify(dishRepository, never()).findActiveByRestaurant(any(), any(), anyInt(), anyInt());
    }

    @Test
    void shouldRejectInvalidSize() {
        assertThrows(BusinessException.class, () -> useCase.execute(5L, null, 0, 0));
    }
}
