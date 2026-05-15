package com.calzadosdlopez.calzados_api.domain.entity;

import java.io.Serializable;
import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "item_pedido")
// CORRECCIÓN: excluir relaciones del toString/equals para evitar el ciclo
// ItemPedido → pedido → items → ItemPedido → ...
@ToString(exclude = {"pedido", "producto"})
@EqualsAndHashCode(exclude = {"pedido", "producto"})
public class ItemPedido implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_item_pedido")
    private Integer idItemPedido;

    @Column(name = "cantidad_docenas", nullable = false)
    private Integer cantidadDocenas;

    // CORRECCIÓN: columnDefinition = "numeric(10,2)" para que PostgreSQL genere
    // la columna como numeric y no como float8, preservando precisión y escala.
    @Column(name = "precio_momento", columnDefinition = "numeric(10,2)")
    private BigDecimal precioMomento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_pedido", nullable = false)
    @JsonBackReference("pedido-items")
    private Pedido pedido;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;
}
