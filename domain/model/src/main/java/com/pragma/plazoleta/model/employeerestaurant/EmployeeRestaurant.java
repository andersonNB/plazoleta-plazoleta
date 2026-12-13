package com.pragma.plazoleta.model.employeerestaurant;
import lombok.Builder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class EmployeeRestaurant {

    private Long id;
    private Long idEmpleado;
    private Long idRestaurante;

}
