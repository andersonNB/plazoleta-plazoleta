package com.pragma.plazoleta.jpa;

import com.pragma.plazoleta.jpa.entity.OrderData;
import com.pragma.plazoleta.jpa.entity.OrderDishData;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.OrderDish;
import com.pragma.plazoleta.model.order.OrderStatus;
import com.pragma.plazoleta.model.order.gateways.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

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


    private OrderData toData(Order order) {

        OrderData data = new OrderData();
        data.setId(order.getId());
        data.setIdCliente(order.getIdCliente());
        data.setFecha(order.getFecha());
        data.setEstado(order.getEstado());
        data.setIdChef(order.getIdChef());
        data.setIdRestaurante(order.getIdRestaurante());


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
                .platos(dishes)
                .build();

    }
}
