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

import static org.junit.jupiter.api.Assertions.assertEquals;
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
}
