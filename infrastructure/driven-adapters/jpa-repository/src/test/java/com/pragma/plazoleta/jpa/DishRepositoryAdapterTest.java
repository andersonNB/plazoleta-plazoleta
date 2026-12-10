package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.DishData;
import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.reactivecommons.utils.ObjectMapperImp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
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
}
