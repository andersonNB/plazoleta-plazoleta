package com.pragma.plazoleta.model.order;

import java.util.List;

public enum OrderStatus {

    PENDIENTE,
    EN_PREPARACION,
    LISTO,
    ENTREGADO,
    CANCELADO;


    public static List<OrderStatus> inProgress() {

        return List.of(PENDIENTE, EN_PREPARACION, LISTO);

    }


    public boolean canChangeTo(OrderStatus nuevo){
        return switch (this){
            case PENDIENTE -> nuevo == EN_PREPARACION || nuevo == CANCELADO;
            case EN_PREPARACION -> nuevo == LISTO;
            case LISTO -> nuevo == ENTREGADO;
            case ENTREGADO, CANCELADO -> false;
        };
    }
}
