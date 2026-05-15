package com.calzadosdlopez.calzados_api.domain.entity;

import java.io.Serializable;
import java.util.List;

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
@Table(name = "cliente")
@ToString(exclude = "pedidos")
@EqualsAndHashCode(exclude = "pedidos")
public class Cliente implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final int UMBRAL_CLIENTE_RECURRENTE = 5;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cliente")
    private Integer idCliente;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_documento", nullable = false, length = 10)
    private TipoDocumento tipoDocumento;

    @Column(name = "numero_documento", nullable = false, length = 11, unique = true)
    private String numeroDocumento;

    @Column(name = "telefono", length = 15)
    private String telefono;

    /**
     * Cantidad de pedidos en estado ENTREGADO que tiene el cliente.
     * Un cliente es "nuevo" mientras no haya completado más de 5 entregas.
     */
    @Builder.Default
    @Column(name = "pedidos_entregados", nullable = false)
    private Integer pedidosEntregados = 0;

    /**
     * Regla de negocio: un cliente es nuevo hasta completar su quinto pedido entregado.
     * Este método centraliza la regla — ningún otro componente debe comparar
     * pedidosEntregados directamente.
     */
    public boolean esNuevo() {
        return pedidosEntregados < UMBRAL_CLIENTE_RECURRENTE;
    }

    /**
     * Incrementa el contador de pedidos entregados.
     * Llamar solo cuando un pedido pasa a estado ENTREGADO.
     */
    public void registrarEntrega() {
        this.pedidosEntregados++;
    }

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference("cliente-pedidos")
    private List<Pedido> pedidos;
}

