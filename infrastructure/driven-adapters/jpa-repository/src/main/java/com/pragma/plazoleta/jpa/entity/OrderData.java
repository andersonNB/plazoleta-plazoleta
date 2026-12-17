package com.pragma.plazoleta.jpa.entity;


import com.pragma.plazoleta.model.order.OrderStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedidos")
@Getter
@Setter
@NoArgsConstructor
public class OrderData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "id_cliente")
    private Long idCliente;
    private LocalDateTime fecha;
    @Enumerated(EnumType.STRING)
    private OrderStatus estado;
    @Column(name = "id_chef")
    private Long idChef;
    @Column(name = "id_restaurante")
    private Long idRestaurante;
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 50)
    private List<OrderDishData> platos = new ArrayList<>();
    @Column(length = 6)
    private String pin;

}
