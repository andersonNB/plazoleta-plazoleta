package com.pragma.plazoleta.model.efficiency;

import com.pragma.plazoleta.model.order.OrderStatus;
import com.pragma.plazoleta.model.traceability.Traceability;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Getter
@AllArgsConstructor
public class OrderDuration {

    private final Long idPedido;
    private final Long idEmpleado;
    private final String correoEmpleado;
    private final LocalDateTime inicio;
    private final LocalDateTime fin;
    private final Duration duracion;


    public static Optional<OrderDuration> from(List<Traceability> logsDelPedido) {
        Optional<Traceability> created = find(logsDelPedido, OrderStatus.PENDIENTE);
        Optional<Traceability> assigned = find(logsDelPedido, OrderStatus.EN_PREPARACION);
        Optional<Traceability> delivered = find(logsDelPedido, OrderStatus.ENTREGADO);

        if (created.isEmpty() || assigned.isEmpty() || delivered.isEmpty()) {
            return Optional.empty();
        }

        LocalDateTime inicio = created.get().getFecha();
        LocalDateTime fin = delivered.get().getFecha();

        return Optional.of(
                new OrderDuration(created.get().getIdPedido(), assigned.get().getIdEmpleado(), assigned.get().getCorreoEmpleado(),
                        inicio, fin, Duration.between(inicio, fin))
        );
    }


    private static Optional<Traceability> find(List<Traceability> logs, OrderStatus estado) {
        return logs.stream().filter(log -> log.getEstadoNuevo() == estado).findFirst();
    }

}
