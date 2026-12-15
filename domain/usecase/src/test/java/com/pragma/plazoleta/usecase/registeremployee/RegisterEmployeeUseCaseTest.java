package com.pragma.plazoleta.usecase.registeremployee;

import com.pragma.plazoleta.model.exception.BusinessException;
import com.pragma.plazoleta.model.employeerestaurant.EmployeeRestaurant;
import com.pragma.plazoleta.model.employeerestaurant.gateways.EmployeeRestaurantRepository;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// HU-6 (Plazoleta): guardar la relación empleado -> restaurante, solo si el restaurante es de quien llama.
@ExtendWith(MockitoExtension.class)
class RegisterEmployeeUseCaseTest {

    @Mock
    private EmployeeRestaurantRepository employeeRestaurantRepository;
    @Mock
    private RestaurantRepository restaurantRepository;

    @InjectMocks
    private RegisterEmployeeUseCase useCase;

    private void restaurantOfOwner7() {
        when(restaurantRepository.findById(5L))
                .thenReturn(Optional.of(Restaurant.builder().id(5L).idPropietario(7L).build()));
    }

    @Test
    void shouldSaveRelationWhenRestaurantBelongsToCaller() {
        restaurantOfOwner7();
        when(employeeRestaurantRepository.save(any(EmployeeRestaurant.class)))
                .thenAnswer(inv -> ((EmployeeRestaurant) inv.getArgument(0)).toBuilder().id(1L).build());

        EmployeeRestaurant saved = useCase.execute(5L, 20L, 7L);

        ArgumentCaptor<EmployeeRestaurant> captor = ArgumentCaptor.forClass(EmployeeRestaurant.class);
        verify(employeeRestaurantRepository).save(captor.capture());
        assertEquals(20L, captor.getValue().getIdEmpleado());
        assertEquals(5L, captor.getValue().getIdRestaurante());
        assertEquals(1L, saved.getId());
    }

    @Test
    void shouldThrowForbiddenWhenRestaurantBelongsToAnotherOwner() {
        restaurantOfOwner7();

        ForbiddenException ex = assertThrows(ForbiddenException.class, () -> useCase.execute(5L, 20L, 8L));

        assertEquals("No eres el propietario de este restaurante", ex.getMessage());
        verify(employeeRestaurantRepository, never()).save(any());
    }

    @Test
    void shouldThrowNotFoundWhenRestaurantDoesNotExist() {
        when(restaurantRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> useCase.execute(5L, 20L, 7L));
        verify(employeeRestaurantRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenEmployeeIsNull() {
        assertThrows(BusinessException.class, () -> useCase.execute(5L, null, 7L));
        verifyNoInteractions(restaurantRepository, employeeRestaurantRepository);
    }
}
