package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.config.JpaConfig;
import com.pragma.plazoleta.model.commons.PageResult;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.OrderDish;
import com.pragma.plazoleta.model.order.OrderStatus;
import com.pragma.plazoleta.model.order.gateways.OrderRepository;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

// HU-12 contra una BD real en memoria (H2): filtro, orden, paginación y carga de los platos (relación LAZY).
// Con mocks no se ve un LazyInitializationException: aquí sí.
@SpringBootTest(classes = OrderRepositoryAdapterH2Test.Config.class, properties = {
        "spring.datasource.url=jdbc:h2:mem:pedidos;MODE=MySQL",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driverClassName=org.h2.Driver",
        "spring.jpa.databasePlatform=org.hibernate.dialect.H2Dialect"})
class OrderRepositoryAdapterH2Test {

    private static final LocalDateTime NOON = LocalDateTime.of(2026, 12, 15, 12, 0);

    @Configuration
    @EnableAutoConfiguration
    @EnableJpaRepositories(basePackageClasses = OrderDataRepository.class)
    @Import({JpaConfig.class, OrderRepositoryAdapter.class})
    static class Config {
    }

    @Autowired
    private OrderRepository gateway;
    @Autowired
    private OrderDataRepository repository;
    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @BeforeEach
    void cleanDatabase() {
        repository.deleteAll();
    }

    private Long save(long restaurante, OrderStatus estado, LocalDateTime fecha) {
        return gateway.save(Order.builder().idCliente(9L).idRestaurante(restaurante).estado(estado).fecha(fecha)
                .platos(List.of(OrderDish.builder().idPlato(10L).cantidad(2).build(),
                        OrderDish.builder().idPlato(11L).cantidad(1).build()))
                .build()).getId();
    }

    @Test
    void shouldReturnOnlyMatchingOrdersOldestFirstWithTheirDishes() {
        Long newest = save(5, OrderStatus.PENDIENTE, NOON.plusHours(1));
        Long oldest = save(5, OrderStatus.PENDIENTE, NOON);
        save(5, OrderStatus.LISTO, NOON);       // otro estado
        save(6, OrderStatus.PENDIENTE, NOON);   // otro restaurante

        PageResult<Order> result = gateway.findByRestaurantAndStatus(5L, OrderStatus.PENDIENTE, 0, 10);

        assertEquals(List.of(oldest, newest), result.getContent().stream().map(Order::getId).toList());
        Order first = result.getContent().get(0);
        assertEquals(NOON, first.getFecha());
        assertEquals(9L, first.getIdCliente());
        assertEquals(2, first.getPlatos().size());
        assertEquals(2, first.getPlatos().get(0).getCantidad());
    }

    @Test
    void shouldPaginate() {
        save(5, OrderStatus.PENDIENTE, NOON);
        save(5, OrderStatus.PENDIENTE, NOON.plusHours(1));
        Long third = save(5, OrderStatus.PENDIENTE, NOON.plusHours(2));

        PageResult<Order> result = gateway.findByRestaurantAndStatus(5L, OrderStatus.PENDIENTE, 1, 2);

        assertEquals(List.of(third), result.getContent().stream().map(Order::getId).toList());
        assertEquals(1, result.getPage());
        assertEquals(2, result.getSize());
        assertEquals(3, result.getTotalElements());
        assertEquals(2, result.getTotalPages());
    }

    @Test
    void shouldLoadDishesOfAllOrdersInOneQuery() {
        for (int i = 0; i < 5; i++) {
            save(5, OrderStatus.PENDIENTE, NOON.plusMinutes(i));
        }
        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.setStatisticsEnabled(true);
        statistics.clear();

        gateway.findByRestaurantAndStatus(5L, OrderStatus.PENDIENTE, 0, 10);

        // 1 de pedidos + 1 de platos. Sin @BatchSize serían 1 + 5 (problema N+1).
        long queries = statistics.getPrepareStatementCount();
        assertTrue(queries <= 2, "Consultas ejecutadas: " + queries);
    }

    // HU-13: de dos empleados que leyeron PENDIENTE, solo el primero se queda con el pedido.
    @Test
    void onlyTheFirstEmployeeShouldTakeTheOrder() {
        Long id = save(5, OrderStatus.PENDIENTE, NOON);
        Order read = gateway.findById(id).orElseThrow();
        Order first = read.toBuilder().estado(OrderStatus.EN_PREPARACION).idChef(20L).build();
        Order second = read.toBuilder().estado(OrderStatus.EN_PREPARACION).idChef(21L).build();

        assertTrue(gateway.updateIfStatus(first, OrderStatus.PENDIENTE));
        assertFalse(gateway.updateIfStatus(second, OrderStatus.PENDIENTE));

        Order stored = gateway.findById(id).orElseThrow();
        assertEquals(20L, stored.getIdChef());
        assertEquals(OrderStatus.EN_PREPARACION, stored.getEstado());
        assertEquals(2, stored.getPlatos().size());   // los platos no se tocan
        assertEquals(NOON, stored.getFecha());
    }

    @Test
    void shouldUpdateOnlyTheGivenOrder() {
        Long id = save(5, OrderStatus.PENDIENTE, NOON);
        Long other = save(5, OrderStatus.PENDIENTE, NOON);

        gateway.updateIfStatus(gateway.findById(id).orElseThrow().changeStatus(OrderStatus.EN_PREPARACION), OrderStatus.PENDIENTE);

        assertEquals(OrderStatus.PENDIENTE, gateway.findById(other).orElseThrow().getEstado());
        assertEquals(Optional.empty(), gateway.findById(999999L));
    }

    // HU-14: el PIN se guarda con el cambio a LISTO y se borra si hay que devolver el pedido.
    @Test
    void shouldSaveAndClearThePin() {
        Long id = save(5, OrderStatus.EN_PREPARACION, NOON);
        Order inPreparation = gateway.findById(id).orElseThrow();
        Order ready = inPreparation.toBuilder().estado(OrderStatus.LISTO).pin("012345").build();

        assertTrue(gateway.updateIfStatus(ready, OrderStatus.EN_PREPARACION));
        assertEquals("012345", gateway.findById(id).orElseThrow().getPin());

        assertTrue(gateway.updateIfStatus(inPreparation, OrderStatus.LISTO));
        Order restored = gateway.findById(id).orElseThrow();
        assertNull(restored.getPin());
        assertEquals(OrderStatus.EN_PREPARACION, restored.getEstado());
    }

}
