package com.pragma.plazoleta.model.traceability.gateways;

import com.pragma.plazoleta.model.traceability.Traceability;

import java.util.List;

public interface TraceabilityGateway {

    void register(Traceability traceability);

    List<Traceability> findByRestaurant(Long idRestaurante);

}
