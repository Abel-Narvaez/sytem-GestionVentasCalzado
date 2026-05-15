package com.calzadosdlopez.calzados_api.domain.entity;

import java.io.Serializable;
import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "producto")
public class Producto implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Integer idProducto;

    @Column(name = "modelo", nullable = false, length = 150)
    private String modelo;

    @Column(name = "temporada", nullable = false, length = 150)
    private String temporada;

    @Column(name = "url_imagen", nullable = false, length = 150)
    private String urlImagen;

    // precision y scale declarados para que Hibernate genere numeric(10,2) correctamente.
    @Column(name = "precio_docena", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioDocena;

    @Column(name = "stock_disponible")
    private Integer stock;
}