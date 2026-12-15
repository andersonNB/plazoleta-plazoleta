package com.pragma.plazoleta.model.restaurant;

import com.pragma.plazoleta.model.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Reglas propias del restaurante (HU-2): se prueban sin Spring, sin BD y sin mocks.
class RestaurantTest {

    private Restaurant.RestaurantBuilder valid() {
        return Restaurant.builder().nombre("Sabor 21").nit("900123456").direccion("Calle 1")
                .telefono("+573005698325").urlLogo("https://logo.png").idPropietario(7L);
    }

    private void expectError(Restaurant restaurant, String message) {
        assertEquals(message, assertThrows(BusinessException.class, restaurant::validate).getMessage());
    }

    @Test
    void shouldAcceptValidRestaurant() {
        assertDoesNotThrow(() -> valid().build().validate());
    }

    @ParameterizedTest
    @ValueSource(strings = {"+573005698325", "3005698325", "1"})
    void shouldAcceptValidPhones(String phone) {
        assertDoesNotThrow(() -> valid().telefono(phone).build().validate());
    }

    @ParameterizedTest
    @ValueSource(strings = {"+5730056983251", "5730056983251", "300-569", "+"})
    void shouldRejectInvalidPhones(String phone) {
        expectError(valid().telefono(phone).build(), "El teléfono debe tener máximo 13 caracteres y puede iniciar con +");
    }

    @Test
    void shouldRejectInvalidFields() {
        expectError(valid().nombre(null).build(), "El nombre es obligatorio");
        expectError(valid().nombre(" ").build(), "El nombre es obligatorio");
        expectError(valid().nombre("21").build(), "El nombre no puede ser solo números");
        expectError(valid().nit("").build(), "El NIT es obligatorio");
        expectError(valid().nit("900ABC").build(), "El NIT debe ser numérico");
        expectError(valid().direccion(null).build(), "La dirección es obligatoria");
        expectError(valid().telefono(null).build(), "El teléfono es obligatorio");
        expectError(valid().urlLogo(null).build(), "La URL del logo es obligatoria");
        expectError(valid().idPropietario(null).build(), "El id del propietario es obligatorio");
    }
}
