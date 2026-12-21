package com.pragma.plazoleta.model.traceability;

import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.OrderStatus;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
@Builder
public class Traceability {


    private final Long idPedido;
    private final Long idCliente;
    private final String correoCliente;
    private final OrderStatus estadoAnterior;
    private final OrderStatus estadoNuevo;
    private final Long idEmpleado;
    private final String correoEmpleado;
    private final Long idRestaurante;
    private final LocalDateTime fecha;


    public static Traceability of(Order order, OrderStatus estadoAnterior, String correoCliente, Long idEmpleado, String correoEmpleado) {
        return Traceability.builder()
                .idPedido(order.getId())
                .idCliente(order.getIdCliente())
                .correoCliente(correoCliente)
                .estadoAnterior(estadoAnterior)
                .estadoNuevo(order.getEstado())
                .idEmpleado(idEmpleado)
                .correoEmpleado(correoEmpleado)
                .idRestaurante(order.getIdRestaurante())
                .build();
    }

}
