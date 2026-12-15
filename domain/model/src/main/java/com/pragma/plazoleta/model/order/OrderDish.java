package com.pragma.plazoleta.model.order;


import com.pragma.plazoleta.model.constants.ErrorMessages;
import com.pragma.plazoleta.model.validation.DomainValidator;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class OrderDish {

    private Long idPlato;
    private Integer cantidad;


    public void validate() {
        DomainValidator.requireNotNull(idPlato, ErrorMessages.DISH_ID_REQUIRED);
        DomainValidator.requirePositive(cantidad, ErrorMessages.INVALID_QUANTITY);
    }

}
