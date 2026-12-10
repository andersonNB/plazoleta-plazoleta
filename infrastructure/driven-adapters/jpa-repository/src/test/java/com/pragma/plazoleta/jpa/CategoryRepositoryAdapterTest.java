package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.CategoryData;
import com.pragma.plazoleta.model.category.Category;
import com.pragma.plazoleta.model.category.gateways.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.reactivecommons.utils.ObjectMapperImp;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

class CategoryRepositoryAdapterTest {

    @Mock
    private CategoryDataRepository repository;

    private CategoryRepository gateway;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        gateway = new CategoryRepositoryAdapter(repository, new ObjectMapperImp());
    }

    @Test
    void shouldReturnCategoryWhenExists() {
        when(repository.findById(2L)).thenReturn(Optional.of(new CategoryData(2L, "Bebidas", "Frías")));

        Optional<Category> result = gateway.findById(2L);

        assertTrue(result.isPresent());
        assertEquals("Bebidas", result.get().getNombre());
    }

    @Test
    void shouldReturnEmptyWhenCategoryDoesNotExist() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertTrue(gateway.findById(99L).isEmpty());
    }
}
