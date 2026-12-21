package com.pragma.plazoleta.api.dto;

import com.pragma.plazoleta.model.efficiency.EfficiencyReport;
import com.pragma.plazoleta.model.efficiency.EmployeeRanking;
import com.pragma.plazoleta.model.efficiency.OrderDuration;

import java.time.LocalDateTime;
import java.util.List;

public record EfficiencyResponse(List<OrderTime> pedidos, List<EmployeeTime> ranking) {

    public record OrderTime(Long idPedido, Long idEmpleado, String correoEmpleado, LocalDateTime inicio,
                            LocalDateTime fin, long duracionSegundos) {

        static OrderTime from(OrderDuration order) {
            return new OrderTime(order.getIdPedido(), order.getIdEmpleado(), order.getCorreoEmpleado(),
                    order.getInicio(), order.getFin(), order.getDuracion().toSeconds());
        }

    }


    public record EmployeeTime(Long idEmpleado, String correoEmpleado, int pedidos, long promedioSegundos) {

        static EmployeeTime from(EmployeeRanking employee) {
            return new EmployeeTime(employee.getIdEmpleado(), employee.getCorreoEmpleado(), employee.getPedidos(),
                    employee.getPromedio().toSeconds());
        }
    }


    public static EfficiencyResponse from(EfficiencyReport report) {
        return new EfficiencyResponse(
                report.getPedidos().stream().map(OrderTime::from).toList(),
                report.getRanking().stream().map(EmployeeTime::from).toList()
        );
    }

}
