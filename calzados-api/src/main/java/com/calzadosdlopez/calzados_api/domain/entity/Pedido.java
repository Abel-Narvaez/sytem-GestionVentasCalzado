package com.calzadosdlopez.calzados_api.domain.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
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
@Table(name = "pedido")
@ToString(exclude = {"items", "pagos", "cliente"})
@EqualsAndHashCode(exclude = {"items", "pagos", "cliente"})
public class Pedido implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pedido")
    private Integer idPedido;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro;

    @Column(name = "fecha_entrega_pactada")
    private LocalDateTime fechaEntregaPactada;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoPedido estado;

    @Column(name = "costo_total", columnDefinition = "numeric(10,2)")
    private BigDecimal costoTotal;

    @Column(name = "adelanto_pago", columnDefinition = "numeric(10,2)")
    private BigDecimal adelantoPago;
    
 // Usuario que registró el pedido
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registrado_por", nullable = true)
    private Usuario registradoPor;

    // Comentario o descripción adicional del pedido
    @Column(name = "comentario", length = 500)
    private String comentario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cliente", nullable = false)
    @JsonBackReference("cliente-pedidos")
    private Cliente cliente;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("pedido-items")
    private List<ItemPedido> items;

    // CORRECCIÓN: faltaba orphanRemoval = true.
    // items sí lo tenía; pagos no — inconsistencia: si se eliminaba un Pago
    // de la lista en Java, Hibernate no lo borraba de la BD.
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL,
               fetch = FetchType.LAZY, orphanRemoval = true)
    @JsonManagedReference("pedido-pagos")
    private List<Pago> pagos;
}