package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.OrderData;
import com.pragma.plazoleta.jpa.entity.OrderDishData;
import com.pragma.plazoleta.model.commons.PageResult;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.OrderDish;
import com.pragma.plazoleta.model.order.OrderStatus;
import com.pragma.plazoleta.model.order.gateways.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class OrderRepositoryAdapter implements OrderRepository {

    private final OrderDataRepository repository;

    @Override
    public Order save(Order order) {
        return toEntity(repository.save(toData(order)));
    }

    @Override
    public boolean existsByClientAndStatusIn(Long idCliente, List<OrderStatus> estados) {
        return repository.existsByIdClienteAndEstadoIn(idCliente, estados);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<Order> findByRestaurantAndStatus(Long idRestaurante, OrderStatus estado, int page, int size) {


        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("fecha", "id").ascending());

        Page<OrderData> result = repository.findByIdRestauranteAndEstado(idRestaurante, estado, pageRequest);

        List<Order> orders = result.getContent().stream().map(this::toEntity).toList();

        return new PageResult<>(orders, result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Order> findById(Long id) {
        return repository.findById(id).map(this::toEntity);
    }

    @Override
    @Transactional
    public boolean updateIfStatus(Order order, OrderStatus estadoActual) {
        return repository.updateIfStatus(order.getId(), estadoActual, order.getEstado(), order.getIdChef(), order.getPin()) == 1;
    }

    private OrderData toData(Order order) {

        OrderData data = new OrderData();
        data.setId(order.getId());
        data.setIdCliente(order.getIdCliente());
        data.setFecha(order.getFecha());
        data.setEstado(order.getEstado());
        data.setIdChef(order.getIdChef());
        data.setIdRestaurante(order.getIdRestaurante());
        data.setPin(order.getPin());


        for (OrderDish dish : order.getPlatos()) {
            OrderDishData dishData = new OrderDishData();

            dishData.setPedido(data);
            dishData.setIdPlato(dish.getIdPlato());
            dishData.setCantidad(dish.getCantidad());
            data.getPlatos().add(dishData);
        }

        return data;
    }


    private Order toEntity(OrderData data) {

        List<OrderDish> dishes = data.getPlatos().stream()
                .map(dish ->
                        OrderDish.builder()
                                .idPlato(dish.getIdPlato())
                                .cantidad(dish.getCantidad())
                                .build()
                ).toList();


        return Order.builder()
                .id(data.getId())
                .idCliente(data.getIdCliente())
                .fecha(data.getFecha())
                .estado(data.getEstado())
                .idChef(data.getIdChef())
                .idRestaurante(data.getIdRestaurante())
                .pin(data.getPin())
                .platos(dishes)
                .build();

    }
}
