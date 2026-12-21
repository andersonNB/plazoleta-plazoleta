package com.pragma.plazoleta.model.efficiency;

import com.pragma.plazoleta.model.order.OrderStatus;
import com.pragma.plazoleta.model.traceability.Traceability;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// HU-18: duración = de PENDIENTE a ENTREGADO; el empleado es quien lo tomó (EN_PREPARACION).
class EfficiencyReportTest {

    private static final LocalDateTime NOON = LocalDateTime.of(2026, 12, 20, 12, 0);

    private static Traceability log(long pedido, OrderStatus estado, Long empleado, int minuto) {
        return Traceability.builder().idPedido(pedido).idRestaurante(5L).estadoNuevo(estado).idEmpleado(empleado)
                .correoEmpleado(empleado == null ? null : empleado + "@correo.com").fecha(NOON.plusMinutes(minuto)).build();
    }

    private static List<Traceability> delivered(long pedido, long empleado, int minutos) {
        return List.of(log(pedido, OrderStatus.PENDIENTE, null, 0),
                log(pedido, OrderStatus.EN_PREPARACION, empleado, 2),
                log(pedido, OrderStatus.LISTO, empleado, minutos - 1),
                log(pedido, OrderStatus.ENTREGADO, 30L, minutos));
    }

    @Test
    void shouldCalculateEachOrderAndRankEmployeesByAverage() {
        List<Traceability> logs = new ArrayList<>();
        logs.addAll(delivered(1, 20, 30));
        logs.addAll(delivered(2, 21, 10));
        logs.addAll(delivered(3, 20, 50));

        EfficiencyReport report = EfficiencyReport.from(logs);

        assertEquals(List.of(3L, 1L, 2L), report.getPedidos().stream().map(OrderDuration::getIdPedido).toList());
        OrderDuration slowest = report.getPedidos().get(0);
        assertEquals(Duration.ofMinutes(50), slowest.getDuracion());
        assertEquals(NOON, slowest.getInicio());
        assertEquals(NOON.plusMinutes(50), slowest.getFin());
        assertEquals(20L, slowest.getIdEmpleado());   // quien lo tomó, no quien lo entregó (30)
        assertEquals("20@correo.com", slowest.getCorreoEmpleado());

        assertEquals(List.of(21L, 20L), report.getRanking().stream().map(EmployeeRanking::getIdEmpleado).toList());
        EmployeeRanking second = report.getRanking().get(1);
        assertEquals(2, second.getPedidos());
        assertEquals(Duration.ofMinutes(40), second.getPromedio());
        assertEquals("20@correo.com", second.getCorreoEmpleado());
    }

    @Test
    void shouldExcludeOrdersThatDidNotFinishOrHaveMissingLogs() {
        List<Traceability> logs = new ArrayList<>(delivered(1, 20, 30));
        logs.add(log(2, OrderStatus.PENDIENTE, null, 0));                 // cancelado
        logs.add(log(2, OrderStatus.CANCELADO, null, 1));
        logs.add(log(3, OrderStatus.PENDIENTE, null, 0));                 // en preparación
        logs.add(log(3, OrderStatus.EN_PREPARACION, 21L, 1));
        logs.add(log(4, OrderStatus.EN_PREPARACION, 21L, 1));             // falta PENDIENTE
        logs.add(log(4, OrderStatus.ENTREGADO, 21L, 9));
        logs.add(log(5, OrderStatus.PENDIENTE, null, 0));                 // falta EN_PREPARACION
        logs.add(log(5, OrderStatus.ENTREGADO, 21L, 9));

        EfficiencyReport report = EfficiencyReport.from(logs);

        assertEquals(List.of(1L), report.getPedidos().stream().map(OrderDuration::getIdPedido).toList());
        assertEquals(List.of(20L), report.getRanking().stream().map(EmployeeRanking::getIdEmpleado).toList());
    }

    @Test
    void shouldBreakTiesByIdToKeepAStableOrder() {
        List<Traceability> logs = new ArrayList<>();
        logs.addAll(delivered(8, 22, 20));
        logs.addAll(delivered(7, 21, 20));

        EfficiencyReport report = EfficiencyReport.from(logs);

        assertEquals(List.of(7L, 8L), report.getPedidos().stream().map(OrderDuration::getIdPedido).toList());
        assertEquals(List.of(21L, 22L), report.getRanking().stream().map(EmployeeRanking::getIdEmpleado).toList());
    }

    @Test
    void shouldReturnEmptyReportWithoutLogs() {
        EfficiencyReport report = EfficiencyReport.from(List.of());

        assertTrue(report.getPedidos().isEmpty());
        assertTrue(report.getRanking().isEmpty());
    }
}
