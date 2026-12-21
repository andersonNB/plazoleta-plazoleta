package com.pragma.plazoleta.model.efficiency;


import com.pragma.plazoleta.model.traceability.Traceability;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Getter
@AllArgsConstructor
public class EfficiencyReport {

    private final List<OrderDuration> pedidos;

    private final List<EmployeeRanking> ranking;


    public static EfficiencyReport from(List<Traceability> logs) {


        List<OrderDuration> pedidos = logs.stream()
                .collect(Collectors.groupingBy(Traceability::getIdPedido))
                .values().stream()
                .map(OrderDuration::from)
                .flatMap(Optional::stream)
                .sorted(Comparator.comparing(OrderDuration::getDuracion).reversed().thenComparing(OrderDuration::getIdPedido))
                .toList();

        List<EmployeeRanking> ranking = pedidos.stream()
                .collect(Collectors.groupingBy(OrderDuration::getIdEmpleado))
                .values().stream()
                .map(EmployeeRanking::of)
                .sorted(Comparator.comparing(EmployeeRanking::getPromedio)
                        .thenComparing(EmployeeRanking::getIdEmpleado))
                .toList();


        return new EfficiencyReport(pedidos, ranking);
    }

}
