package com.pragma.plazoleta.model.dish;

import com.pragma.plazoleta.model.constants.ErrorMessages;
import com.pragma.plazoleta.model.validation.DomainValidator;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class Dish {

    private Long id;
    private String nombre;
    private Integer precio;
    private String descripcion;
    private String urlImagen;
    private Long idCategoria;
    private Long idRestaurante;
    private Boolean activo;

    public void validate() {
        DomainValidator.requireText(nombre, ErrorMessages.NAME_REQUIRED);
        validatePriceAndDescription();
        DomainValidator.requireText(urlImagen, ErrorMessages.IMAGE_REQUIRED);
        DomainValidator.requireNotNull(idCategoria, ErrorMessages.CATEGORY_REQUIRED);
        DomainValidator.requireNotNull(idRestaurante, ErrorMessages.RESTAURANT_REQUIRED);
    }

    public void validatePriceAndDescription() {
        DomainValidator.requirePositive(precio, ErrorMessages.INVALID_PRICE);
        DomainValidator.requireText(descripcion, ErrorMessages.DESCRIPTION_REQUIRED);
    }

}
