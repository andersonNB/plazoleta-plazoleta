package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.RestaurantData;
import com.pragma.plazoleta.model.commons.PageResult;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.reactivecommons.utils.ObjectMapperImp;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Prueba el adaptador VISTO DESDE EL DOMINIO: el caso de uso solo conoce la interfaz RestaurantRepository.
class RestaurantRepositoryAdapterTest {

    @Mock
    private RestaurantDataRepository repository;

    // Declarado con el tipo del GATEWAY, no del adaptador: si el adaptador no hace "implements RestaurantRepository",
    // este test no compila, y en la app real Spring no encontraría quién inyectar en CreateRestaurantUseCase.
    private RestaurantRepository gateway;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        gateway = new RestaurantRepositoryAdapter(repository, new ObjectMapperImp());
    }

    @Test
    void shouldSaveThroughTheGatewayAndReturnRestaurantWithId() {
        // La BD responde con la fila guardada y su id autogenerado.
        when(repository.save(any(RestaurantData.class))).thenReturn(
                new RestaurantData(5L, "Sabor 21", "Calle 1", "+573005698325", "https://logo.png", "900123456", 7L));

        // El caso de uso llama save sobre la interfaz; el adaptador hace el trabajo real (delega a Spring Data).
        Restaurant saved = gateway.save(Restaurant.builder().nombre("Sabor 21").idPropietario(7L).build());

        // Se delegó al repositorio real (no es un stub que devuelve null).
        verify(repository).save(any(RestaurantData.class));
        // Y vuelve como modelo de dominio con el id de la BD.
        assertEquals(5L, saved.getId());
        assertEquals("Sabor 21", saved.getNombre());
    }

    @Test
    void shouldDelegateNitExistenceToRepository() {
        // HU-2 c3: NIT único.
        when(repository.existsByNit("900123456")).thenReturn(true);
        when(repository.existsByNit("111")).thenReturn(false);

        assertTrue(gateway.existsByNit("900123456"));
        assertFalse(gateway.existsByNit("111"));
    }

    // HU-9: la BD ordena por nombre y corta la página; el adaptador traduce Page (Spring) a PageResult (dominio).
    @Test
    void shouldAskForSortedPageAndConvertToPageResult() {
        RestaurantData alfa = new RestaurantData(1L, "Alfa", "Calle 1", "+57300", "https://a.png", "900", 7L);
        RestaurantData media = new RestaurantData(2L, "Media", "Calle 2", "+57300", "https://m.png", "901", 7L);
        when(repository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(alfa, media), PageRequest.of(0, 2), 3));

        PageResult<Restaurant> result = gateway.findPage(0, 2);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(repository).findAll(captor.capture());
        // El id desempata: dos restaurantes con el mismo nombre no cambian de página entre consultas.
        assertEquals(Sort.by("nombre", "id").ascending(), captor.getValue().getSort());
        assertEquals(0, captor.getValue().getPageNumber());
        assertEquals(2, captor.getValue().getPageSize());
        assertEquals("Alfa", result.getContent().get(0).getNombre());
        assertEquals(3, result.getTotalElements());
        assertEquals(2, result.getTotalPages());
    }
}
