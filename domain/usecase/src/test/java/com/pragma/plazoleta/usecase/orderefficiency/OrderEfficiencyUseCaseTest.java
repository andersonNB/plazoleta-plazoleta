package com.pragma.plazoleta.usecase.orderefficiency;

import com.pragma.plazoleta.model.efficiency.EfficiencyReport;
import com.pragma.plazoleta.model.exception.ForbiddenException;
import com.pragma.plazoleta.model.exception.NotFoundException;
import com.pragma.plazoleta.model.order.OrderStatus;
import com.pragma.plazoleta.model.restaurant.Restaurant;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import com.pragma.plazoleta.model.traceability.Traceability;
import com.pragma.plazoleta.model.traceability.gateways.TraceabilityGateway;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

// HU-18: solo el propietario del restaurante ve la eficiencia; si no lo es, ni se consulta Trazabilidad.
@ExtendWith(MockitoExtension.class)
class OrderEfficiencyUseCaseTest {

    private static final Long OWNER = 7L;
    private static final LocalDateTime NOON = LocalDateTime.of(2026, 12, 20, 12, 0);

    @Mock
    private RestaurantRepository restaurantRepository;
    @Mock
    private TraceabilityGateway traceabilityGateway;

    @InjectMocks
    private OrderEfficiencyUseCase useCase;

    private void restaurantOwnedBy(long owner) {
        when(restaurantRepository.findById(5L)).thenReturn(Optional.of(Restaurant.builder().id(5L).idPropietario(owner).build()));
    }

    @Test
    void shouldBuildReportFromRestaurantLogs() {
        restaurantOwnedBy(OWNER);
        when(traceabilityGateway.findByRestaurant(5L)).thenReturn(List.of(
                Traceability.builder().idPedido(1L).estadoNuevo(OrderStatus.PENDIENTE).fecha(NOON).build(),
                Traceability.builder().idPedido(1L).estadoNuevo(OrderStatus.EN_PREPARACION).idEmpleado(20L).fecha(NOON.plusMinutes(1)).build(),
                Traceability.builder().idPedido(1L).estadoNuevo(OrderStatus.ENTREGADO).idEmpleado(20L).fecha(NOON.plusMinutes(25)).build()));

        EfficiencyReport report = useCase.execute(5L, OWNER);

        assertEquals(1, report.getPedidos().size());
        assertEquals(25, report.getPedidos().get(0).getDuracion().toMinutes());
        assertEquals(20L, report.getRanking().get(0).getIdEmpleado());
    }

    @Test
    void shouldRejectOwnerOfAnotherRestaurantWithoutCallingTraceability() {
        restaurantOwnedBy(8L);

        ForbiddenException ex = assertThrows(ForbiddenException.class, () -> useCase.execute(5L, OWNER));

        assertEquals("No eres el propietario de este restaurante", ex.getMessage());
        verifyNoInteractions(traceabilityGateway);
    }

    @Test
    void shouldReturnNotFoundWhenRestaurantDoesNotExist() {
        when(restaurantRepository.findById(5L)).thenReturn(Optional.empty());

        NotFoundException ex = assertThrows(NotFoundException.class, () -> useCase.execute(5L, OWNER));

        assertEquals("El restaurante no existe", ex.getMessage());
        verifyNoInteractions(traceabilityGateway);
    }
}
