package com.pragma.plazoleta.usecase.createorder;

import com.pragma.plazoleta.model.constants.ErrorMessages;
import com.pragma.plazoleta.model.dish.Dish;
import com.pragma.plazoleta.model.dish.gateways.DishRepository;
import com.pragma.plazoleta.model.exception.BusinessException;
import com.pragma.plazoleta.model.exception.NotFoundException;
import com.pragma.plazoleta.model.order.Order;
import com.pragma.plazoleta.model.order.OrderStatus;
import com.pragma.plazoleta.model.order.gateways.OrderRepository;
import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import com.pragma.plazoleta.model.traceability.Traceability;
import com.pragma.plazoleta.model.traceability.gateways.TraceabilityGateway;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@RequiredArgsConstructor
public class CreateOrderUseCase {

    private final OrderRepository orderRepository;
    private final DishRepository dishRepository;
    private final RestaurantRepository restaurantRepository;
    private final TraceabilityGateway traceabilityGateway;


    public Order execute(Order order, Long idCliente, String correoCliente) {

        order.validate();


        if (restaurantRepository.findById(order.getIdRestaurante()).isEmpty()) {
            throw new NotFoundException(ErrorMessages.RESTAURANT_NOT_FOUND);
        }


        if (orderRepository.existsByClientAndStatusIn(idCliente, OrderStatus.inProgress())) {
            throw new BusinessException(ErrorMessages.ORDER_IN_PROGRESS);
        }

        List<Long> ids = order.dishIds();
        List<Dish> dishes = dishRepository.findAllByIds(ids);


        if (dishes.size() != ids.size()) {
            throw new NotFoundException(ErrorMessages.DISHES_NOT_FOUND);
        }


        for (Dish dish : dishes) {
            if (!order.getIdRestaurante().equals(dish.getIdRestaurante())) {
                throw new BusinessException(ErrorMessages.DISHES_FROM_OTHER_RESTAURANT);
            }


            if (!Boolean.TRUE.equals(dish.getActivo())) {
                throw new BusinessException(ErrorMessages.DISH_NOT_AVAILABLE);
            }

        }


        Order newOrder = order.toBuilder()
                .idCliente(idCliente)
                .fecha(LocalDateTime.now())
                .estado(OrderStatus.PENDIENTE)
                .idChef(null)
                .build();

        Order saved = orderRepository.save(newOrder);

        traceabilityGateway.register(
                Traceability.of(saved, null, correoCliente, null, null));


        return saved;
    }

}
