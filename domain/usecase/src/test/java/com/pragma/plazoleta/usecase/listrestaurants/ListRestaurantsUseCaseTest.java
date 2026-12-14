package com.pragma.plazoleta.usecase.listrestaurants;

import com.pragma.plazoleta.model.commons.PageResult;
import com.pragma.plazoleta.model.exception.BusinessException;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// HU-9: valida page/size (R4) y delega; el orden y el corte de página los hace la BD (adaptador).
@ExtendWith(MockitoExtension.class)
class ListRestaurantsUseCaseTest {

    @Mock
    private RestaurantRepository restaurantRepository;

    @InjectMocks
    private ListRestaurantsUseCase useCase;

    @Test
    void shouldDelegatePageAndSizeToGateway() {
        PageResult<Restaurant> page = new PageResult<>(List.of(Restaurant.builder().nombre("Alfa").build()), 1, 2, 3, 2);
        when(restaurantRepository.findPage(1, 2)).thenReturn(page);

        assertSame(page, useCase.execute(1, 2));
    }

    @Test
    void shouldRejectInvalidPageOrSize() {
        assertThrows(BusinessException.class, () -> useCase.execute(0, 0));
        assertThrows(BusinessException.class, () -> useCase.execute(-1, 10));
        verify(restaurantRepository, never()).findPage(anyInt(), anyInt());
    }
}
