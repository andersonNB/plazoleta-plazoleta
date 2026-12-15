package com.pragma.plazoleta.model.dish;

import com.pragma.plazoleta.model.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

// Reglas propias del plato (HU-3 y HU-4).
class DishTest {

    private Dish.DishBuilder valid() {
        return Dish.builder().nombre("Bandeja").precio(1).descripcion("Típica").urlImagen("https://img.png")
                .idCategoria(2L).idRestaurante(5L);
    }

    private void expectError(Dish dish, String message) {
        assertEquals(message, assertThrows(BusinessException.class, dish::validate).getMessage());
    }

    @Test
    void shouldAcceptValidDish() {
        assertDoesNotThrow(() -> valid().build().validate());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void shouldRejectNotPositivePrice(int price) {
        expectError(valid().precio(price).build(), "El precio debe ser mayor que 0");
    }

    @Test
    void shouldRejectInvalidFields() {
        expectError(valid().nombre("").build(), "El nombre es obligatorio");
        expectError(valid().precio(null).build(), "El precio debe ser mayor que 0");
        expectError(valid().descripcion(null).build(), "La descripción es obligatoria");
        expectError(valid().urlImagen(null).build(), "La URL de la imagen es obligatoria");
        expectError(valid().idCategoria(null).build(), "La categoría es obligatoria");
        expectError(valid().idRestaurante(null).build(), "El restaurante es obligatorio");
    }

    @Test
    void shouldValidateOnlyPriceAndDescriptionOnUpdate() {
        // HU-4: un plato viejo con otros datos incompletos se puede modificar igual.
        assertDoesNotThrow(() -> Dish.builder().precio(1000).descripcion("Nueva").build().validatePriceAndDescription());
    }
}
