package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.EmployeeRestaurantData;
import com.pragma.plazoleta.model.employeerestaurant.EmployeeRestaurant;
import com.pragma.plazoleta.model.employeerestaurant.gateways.EmployeeRestaurantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.reactivecommons.utils.ObjectMapperImp;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

// El mapper copia por nombre: idEmpleado / idRestaurante deben llamarse igual en el dominio y en la entidad.
class EmployeeRestaurantRepositoryAdapterTest {

    @Mock
    private EmployeeRestaurantDataRepository repository;

    private EmployeeRestaurantRepository gateway;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        gateway = new EmployeeRestaurantRepositoryAdapter(repository, new ObjectMapperImp());
    }

    @Test
    void shouldSaveAndMapBackWithId() {
        when(repository.save(any(EmployeeRestaurantData.class))).thenAnswer(inv -> {
            EmployeeRestaurantData data = inv.getArgument(0);
            return new EmployeeRestaurantData(1L, data.getIdEmpleado(), data.getIdRestaurante());
        });

        EmployeeRestaurant saved = gateway.save(EmployeeRestaurant.builder().idEmpleado(20L).idRestaurante(5L).build());

        assertEquals(1L, saved.getId());
        assertEquals(20L, saved.getIdEmpleado());
        assertEquals(5L, saved.getIdRestaurante());
    }

    @Test
    void shouldFindByEmployeeId() {
        when(repository.findByIdEmpleado(20L)).thenReturn(Optional.of(new EmployeeRestaurantData(1L, 20L, 5L)));

        Optional<EmployeeRestaurant> result = gateway.findByIdEmpleado(20L);

        assertTrue(result.isPresent());
        assertEquals(5L, result.get().getIdRestaurante());
        when(repository.findByIdEmpleado(99L)).thenReturn(Optional.empty());
        assertTrue(gateway.findByIdEmpleado(99L).isEmpty());
    }
}
