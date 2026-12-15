package com.pragma.plazoleta.usecase.createrestaurant;

import com.pragma.plazoleta.model.exception.RestaurantAlreadyExistsException;
import com.pragma.plazoleta.model.exception.BusinessException;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import com.pragma.plazoleta.model.user.User;
import com.pragma.plazoleta.model.user.gateways.UserGateway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

// Test unitario puro: los dos gateways son mocks. No hay BD ni llamada HTTP real a Usuarios.
@ExtendWith(MockitoExtension.class)
class CreateRestaurantUseCaseTest {

    // Id del usuario que el restaurante dice tener como propietario.
    private static final Long OWNER_ID = 7L;

    // Gateway hacia el microservicio Usuarios (en producción lo implementará el RestConsumer).
    @Mock
    private UserGateway userGateway;
    // Gateway hacia la BD de Plazoleta (en producción lo implementará el adaptador JPA).
    @Mock
    private RestaurantRepository restaurantRepository;

    // El caso de uso REAL; Mockito le pasa los dos mocks por el constructor.
    @InjectMocks
    private CreateRestaurantUseCase useCase;

    // Restaurante como llegaría del DTO: con todos sus datos y el id del propietario.
    private Restaurant buildRestaurant() {
        return Restaurant.builder()
                .nombre("Sabor 21")
                .nit("900123456")
                .direccion("Calle 1 # 2-3")
                .telefono("+573005698325")
                .urlLogo("https://logo.png")
                .idPropietario(OWNER_ID)
                .build();
    }

    // Usuario que "responde" Usuarios, con el rol que cada test necesite.
    private User userWithRole(String rol) {
        return User.builder().id(OWNER_ID).rol(rol).celular("+573001112233").correo("dueno@mail.com").build();
    }

    @Test
    void shouldSaveRestaurantWhenUserIsOwner() {
        // Arrange
        Restaurant restaurant = buildRestaurant();
        // R5: Usuarios dice que el id 7 existe y es PROPIETARIO.
        when(userGateway.findById(OWNER_ID)).thenReturn(Optional.of(userWithRole("PROPIETARIO")));
        // save devuelve lo que recibe, como haría la BD (sin el id autogenerado).
        when(restaurantRepository.save(any(Restaurant.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Restaurant result = useCase.execute(restaurant);

        // Assert
        // Se guardó exactamente el restaurante recibido.
        verify(restaurantRepository).save(restaurant);
        // Y el caso de uso devuelve lo que devolvió el repositorio.
        assertSame(restaurant, result);
    }

    @Test
    void shouldThrowAndNotSaveWhenUserIsNotOwner() {
        // Arrange
        // R5: el usuario existe pero es CLIENTE, no puede ser dueño de un restaurante.
        when(userGateway.findById(OWNER_ID)).thenReturn(Optional.of(userWithRole("CLIENTE")));

        // Act + Assert
        assertThrows(BusinessException.class, () -> useCase.execute(buildRestaurant()));
        // Lo importante: un restaurante con dueño inválido nunca llega a la BD.
        verify(restaurantRepository, never()).save(any());
    }

    @Test
    void shouldThrowAndNotSaveWhenUserDoesNotExist() {
        // Arrange
        // Usuarios no encuentra el id: Optional.empty = "no existe".
        when(userGateway.findById(OWNER_ID)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(BusinessException.class, () -> useCase.execute(buildRestaurant()));
        verify(restaurantRepository, never()).save(any());
    }

    @Test
    void shouldThrowAndNotSaveWhenUserHasNoRole() {
        // Arrange
        // Caso borde: Usuarios devuelve el usuario con rol null (dato incompleto).
        // Debe ser una excepción de negocio clara, no un NullPointerException (que acabaría en 500).
        when(userGateway.findById(OWNER_ID)).thenReturn(Optional.of(userWithRole(null)));

        // Act + Assert
        assertThrows(BusinessException.class, () -> useCase.execute(buildRestaurant()));
        verify(restaurantRepository, never()).save(any());
    }

    @Test
    void shouldThrowAndNotCallUsersWhenNitAlreadyExists() {
        // HU-2 c3: ya hay un restaurante con ese NIT.
        when(restaurantRepository.existsByNit("900123456")).thenReturn(true);

        RestaurantAlreadyExistsException ex = assertThrows(RestaurantAlreadyExistsException.class,
                () -> useCase.execute(buildRestaurant()));

        assertEquals("Ya existe un restaurante con ese NIT", ex.getMessage());
        // El NIT se revisa primero: no se gasta una llamada HTTP a Usuarios.
        verifyNoInteractions(userGateway);
        verify(restaurantRepository, never()).save(any());
    }

    @Test
    void shouldValidateBeforeCallingAnyGateway() {
        // El dominio protege la regla aunque el dato no llegue por el DTO.
        Restaurant invalid = buildRestaurant().toBuilder().nit("900ABC").build();

        BusinessException ex = assertThrows(BusinessException.class, () -> useCase.execute(invalid));

        assertEquals("El NIT debe ser numérico", ex.getMessage());
        verifyNoInteractions(userGateway, restaurantRepository);
    }
}
