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
}
