package com.pragma.plazoleta.model.restaurant;

import com.pragma.plazoleta.model.constants.ErrorMessages;
import com.pragma.plazoleta.model.constants.ValidationPatterns;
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
public class Restaurant {

    private Long id;
    private String nombre;
    private String nit;
    private String direccion;
    private String telefono;
    private String urlLogo;
    private Long idPropietario;


    public boolean isOwnedBy(Long userId) {
        return idPropietario != null && idPropietario.equals(userId);
    }

    public void validate() {
        DomainValidator.requireText(nombre, ErrorMessages.NAME_REQUIRED);
        DomainValidator.requireMatch(nombre, ValidationPatterns.NOT_ONLY_NUMBERS, ErrorMessages.NAME_NOT_ONLY_NUMBERS);
        DomainValidator.requireText(nit, ErrorMessages.NIT_REQUIRED);
        DomainValidator.requireMatch(nit, ValidationPatterns.ONLY_NUMBERS, ErrorMessages.NIT_NUMERIC);
        DomainValidator.requireText(direccion, ErrorMessages.ADDRESS_REQUIRED);
        DomainValidator.requireText(telefono, ErrorMessages.PHONE_REQUIRED);
        DomainValidator.requireMatch(telefono, ValidationPatterns.PHONE, ErrorMessages.PHONE_FORMAT);
        DomainValidator.requireText(urlLogo, ErrorMessages.LOGO_REQUIRED);
        DomainValidator.requireNotNull(idPropietario, ErrorMessages.OWNER_REQUIRED);
    }

}
