package com.pragma.plazoleta.model.order;


import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class OrderDish {

    private Long idPlato;
    private Integer cantidad;


    public boolean hasValidQuantity() {

        return cantidad != null && cantidad > 0;

    }

}
