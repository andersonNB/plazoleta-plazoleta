package com.pragma.plazoleta.jpa.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "pedidos_platos")
@Getter
@Setter
@NoArgsConstructor
public class OrderDishData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_pedido")
    private OrderData pedido;
    @Column(name = "id_plato")
    private Long idPlato;
    private Integer cantidad;

}
