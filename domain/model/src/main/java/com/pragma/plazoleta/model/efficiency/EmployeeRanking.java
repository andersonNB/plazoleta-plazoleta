package com.pragma.plazoleta.model.efficiency;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Duration;
import java.util.List;

@Getter
@AllArgsConstructor
public class EmployeeRanking {

    private final Long idEmpleado;
    private final String correoEmpleado;
    private final int pedidos;
    private final Duration promedio;


    public static EmployeeRanking of(List<OrderDuration> pedidosDelEmpleado) {

        Duration total = pedidosDelEmpleado.stream()
                .map(OrderDuration::getDuracion)
                .reduce(Duration.ZERO, Duration::plus);

        OrderDuration first = pedidosDelEmpleado.get(0);

        return new EmployeeRanking(first.getIdEmpleado(), first.getCorreoEmpleado(), pedidosDelEmpleado.size(),
                total.dividedBy(pedidosDelEmpleado.size())
        );

    }

}
