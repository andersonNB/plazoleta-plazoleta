package com.pragma.plazoleta.jpa.helper;

import com.pragma.plazoleta.jpa.RestaurantDataRepository;
import com.pragma.plazoleta.jpa.RestaurantRepositoryAdapter;
import com.pragma.plazoleta.jpa.entity.RestaurantData;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.reactivecommons.utils.ObjectMapper;
import org.reactivecommons.utils.ObjectMapperImp;
import org.springframework.data.domain.Example;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Prueba las operaciones heredadas de AdapterOperations (save, findById, findAll...) usando RestaurantRepositoryAdapter.
// El test que generó el scaffold usaba Object/"value"; al tipar el adaptador con Restaurant/RestaurantData hay que reescribirlo.
class AdapterOperationsTest {

    // Mock: sin MySQL real en un test unitario; simulamos lo que respondería Spring Data.
    @Mock
    private RestaurantDataRepository repository;

    // Mapper REAL (no mock): justamente queremos comprobar que la conversión RestaurantData <-> Restaurant funciona.
    private final ObjectMapper objectMapper = new ObjectMapperImp();

    private RestaurantRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        // Crea los @Mock de esta clase antes de cada test.
        MockitoAnnotations.openMocks(this);
        // Construimos el adaptador a mano, como lo haría Spring inyectando sus dos dependencias.
        adapter = new RestaurantRepositoryAdapter(repository, objectMapper);
    }

    // Helper: una fila tal como vendría de la tabla restaurantes.
    private RestaurantData buildRestaurantData() {
        return new RestaurantData(1L, "Sabor 21", "Calle 1 # 2-3", "+573005698325",
                "https://logo.png", "900123456", 7L);
    }

    @Test
    void shouldConvertRestaurantToDataSaveItAndConvertBackToDomain() {
        // Captor: atrapa el RestaurantData que el adaptador le pasa al repositorio, para revisar la conversión de ida.
        ArgumentCaptor<RestaurantData> captor = ArgumentCaptor.forClass(RestaurantData.class);
        // Simula que MySQL guardó la fila y le asignó id 1.
        when(repository.save(any(RestaurantData.class))).thenReturn(buildRestaurantData());

        // Restaurante de dominio SIN id (aún no existe en BD), como lo deja el caso de uso.
        Restaurant restaurant = Restaurant.builder().nombre("Sabor 21").nit("900123456")
                .urlLogo("https://logo.png").idPropietario(7L).build();
        Restaurant result = adapter.save(restaurant);

        // Ida (Restaurant -> RestaurantData): los campos con @Column(name=...) llegan porque el NOMBRE JAVA es igual al del dominio.
        // Si en RestaurantData se llamara id_propietario, el mapper no lo encontraría y aquí llegaría null.
        verify(repository).save(captor.capture());
        assertEquals(7L, captor.getValue().getIdPropietario());
        assertEquals("https://logo.png", captor.getValue().getUrlLogo());
        // Vuelta (RestaurantData -> Restaurant): el dominio recibe el id generado por la BD.
        assertEquals(1L, result.getId());
        assertEquals(7L, result.getIdPropietario());
    }

    @Test
    void shouldFindByIdAndMapToDomain() {
        // Simula que la fila con id 1 existe.
        when(repository.findById(1L)).thenReturn(Optional.of(buildRestaurantData()));

        Optional<Restaurant> result = adapter.findById(1L);

        // findById devuelve Optional: primero comprobamos que la "caja" trae algo.
        assertTrue(result.isPresent());
        // El nit es String (puede tener ceros a la izquierda) y debe conservarse tal cual al mapear.
        assertEquals("900123456", result.get().getNit());
    }

    @Test
    void shouldReturnEmptyWhenIdDoesNotExist() {
        // Simula que no hay fila con ese id.
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Con .map(this::toEntity), si no hay fila la caja sigue vacía: Optional.empty(), nunca null.
        assertTrue(adapter.findById(99L).isEmpty());
    }

    @Test
    void shouldFindAllAndMapEachRow() {
        // Dos filas en la tabla.
        when(repository.findAll()).thenReturn(List.of(buildRestaurantData(), buildRestaurantData()));

        List<Restaurant> result = adapter.findAll();

        // Cada RestaurantData se convirtió a Restaurant.
        assertEquals(2, result.size());
        assertEquals("Sabor 21", result.get(0).getNombre());
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldFindByExample() {
        // findByExample convierte el Restaurant de ejemplo a RestaurantData y lo envuelve en Example; aceptamos cualquiera.
        when(repository.findAll(any(Example.class))).thenReturn(List.of(buildRestaurantData()));

        List<Restaurant> result = adapter.findByExample(Restaurant.builder().nit("900123456").build());

        assertEquals(1, result.size());
    }
}
