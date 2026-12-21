package com.pragma.plazoleta.consumer;

import com.pragma.plazoleta.model.order.OrderStatus;
import com.pragma.plazoleta.model.traceability.Traceability;

import java.time.LocalDateTime;

public record TraceabilityApiResponse(
        String id,
        Long idPedido,
        Long idCliente,
        String correoCliente,
        LocalDateTime fecha,
        String estadoAnterior,
        String estadoNuevo,
        Long idEmpleado,
        String correoEmpleado,
        Long idRestaurante
) {

    public Traceability toDomain() {
        return Traceability.builder()
                .idPedido(idPedido)
                .idCliente(idCliente)
                .correoCliente(correoCliente)
                .fecha(fecha)
                .estadoAnterior(status(estadoAnterior))
                .estadoNuevo(status(estadoNuevo))
                .idEmpleado(idEmpleado)
                .correoEmpleado(correoEmpleado)
                .idRestaurante(idRestaurante)
                .build();
    }


    private static OrderStatus status(String estado) {
        return estado == null ? null : OrderStatus.valueOf(estado);
    }

}
