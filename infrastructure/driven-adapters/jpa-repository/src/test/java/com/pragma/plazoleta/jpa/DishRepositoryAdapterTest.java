package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.DishData;
import com.pragma.plazoleta.model.commons.PageResult;
import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.reactivecommons.utils.ObjectMapperImp;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Adaptador visto desde el dominio (tipo del gateway) con el mapper real.
class DishRepositoryAdapterTest {

    @Mock
    private DishDataRepository repository;

    private DishRepository gateway;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        gateway = new DishRepositoryAdapter(repository, new ObjectMapperImp());
    }

    @Test
    void shouldMapAllFieldsToDataAndBack() {
        when(repository.save(any(DishData.class))).thenAnswer(inv -> {
            DishData data = inv.getArgument(0);
            data.setId(10L); // la BD asigna el id
            return data;
        });

        Dish saved = gateway.save(Dish.builder().nombre("Bandeja").precio(25000).descripcion("Típica")
                .urlImagen("https://img.png").idCategoria(2L).idRestaurante(5L).activo(true).build());

        // Lo que llegó a Spring Data: nombres Java iguales al dominio => el mapper copió todo.
        ArgumentCaptor<DishData> captor = ArgumentCaptor.forClass(DishData.class);
        verify(repository).save(captor.capture());
        assertEquals("https://img.png", captor.getValue().getUrlImagen());
        assertEquals(2L, captor.getValue().getIdCategoria());
        assertEquals(5L, captor.getValue().getIdRestaurante());

        // Vuelve como dominio con id.
        assertEquals(10L, saved.getId());
        assertEquals(25000, saved.getPrecio());
        assertTrue(saved.getActivo());
    }

    // ---------- HU-10: el adaptador elige la consulta según si llega categoría ----------

    private final DishData bandeja = new DishData(10L, "Bandeja", 25000, "Típica", "https://img.png", 2L, 5L, true);

    @Test
    void shouldUseQueryWithoutCategoryWhenCategoryIsNull() {
        when(repository.findByIdRestauranteAndActivoTrue(eq(5L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(bandeja), PageRequest.of(0, 10), 1));

        PageResult<Dish> result = gateway.findActiveByRestaurant(5L, null, 0, 10);

        assertEquals("Bandeja", result.getContent().get(0).getNombre());
        verify(repository, never()).findByIdRestauranteAndIdCategoriaAndActivoTrue(any(), any(), any());
    }

    @Test
    void shouldUseQueryWithCategoryWhenCategoryArrives() {
        when(repository.findByIdRestauranteAndIdCategoriaAndActivoTrue(eq(5L), eq(2L), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(bandeja), PageRequest.of(0, 10), 1));

        PageResult<Dish> result = gateway.findActiveByRestaurant(5L, 2L, 0, 10);

        assertEquals(1, result.getTotalElements());
        verify(repository, never()).findByIdRestauranteAndActivoTrue(any(), any());
    }

    // HU-11: una sola consulta para todos los platos del pedido (no una por plato).
    @Test
    void shouldFindAllDishesByIdsInOneQuery() {
        when(repository.findAllById(List.of(10L, 11L))).thenReturn(List.of(bandeja,
                new DishData(11L, "Jugo", 5000, "Natural", "https://j.png", 3L, 5L, true)));

        List<Dish> result = gateway.findAllByIds(List.of(10L, 11L));

        assertEquals(2, result.size());
        assertEquals("Jugo", result.get(1).getNombre());
    }
}
