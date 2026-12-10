package com.pragma.plazoleta.jpa.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "platos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DishData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nombre;
    private Integer precio;
    private String descripcion;
    @Column(name = "url_imagen")
    private String urlImagen;
    @Column(name = "id_categoria")
    private Long idCategoria;
    @Column(name = "id_restaurante")
    private Long idRestaurante;
    private Boolean activo;

}
