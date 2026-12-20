package com.pragma.plazoleta.consumer;

import com.pragma.plazoleta.model.order.OrderStatus;
import com.pragma.plazoleta.model.traceability.Traceability;

public record TraceabilityApiRequest(
        Long idPedido,
        Long idCliente,
        String correoCliente,
        String estadoAnterior,
        String estadoNuevo,
        Long idEmpleado,
        String correoEmpleado,
        Long idRestaurante
) {

    public static TraceabilityApiRequest from(
            Traceability traceability
    ) {
        return new
                TraceabilityApiRequest(
                traceability.getIdPedido(),
                traceability.getIdCliente(),
                traceability.getCorreoCliente(),
                name(traceability.getEstadoAnterior()),
                name(traceability.getEstadoNuevo()),
                traceability.getIdEmpleado(),
                traceability.getCorreoEmpleado(),
                traceability.getIdRestaurante()
        );
    }

    private static String name(OrderStatus estado) {
        return estado == null ? null : estado.name();
    }

}
