package com.calzadosdlopez.calzados_api.infrastructure.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.calzadosdlopez.calzados_api.domain.entity.EstadoPedido;
import com.calzadosdlopez.calzados_api.domain.entity.Pedido;

@Repository
// CORRECCIÓN 1: era JpaRepository<Pedido, Long> pero el ID de Pedido es Integer.
// Esto causaba ClassCastException al llamar findById(Integer).
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    // CORRECCIÓN 2: el repo original tenía findByEstado(EstadoPedido) retornando
    // Optional<Pedido>, y el service lo llamaba pasando un Integer (el id del pedido),
    // confundiendo "buscar por estado" con "buscar por ID".
    // Ahora: findAllByEstado busca por estado → List<Pedido>.
    //        findById(Integer) hereda de JpaRepository → Optional<Pedido>.
    @EntityGraph(attributePaths = {
            "cliente",
            "items",
            "items.producto"
    })
    List<Pedido> findAllByEstado(EstadoPedido estado);

    // findById(Integer id) ya viene de JpaRepository — NO redeclarar aquí.
    // Antes se usaba erróneamente findByEstado(idPedido) para buscar por ID.

    @Override
    @EntityGraph(attributePaths = {
            "cliente",
            "items",
            "items.producto"
    })
    List<Pedido> findAll();

    // EntityGraph en findById para cargar las relaciones en una sola query
    // cuando se recupera un pedido por ID (p.ej. al actualizar estado).
    @Override
    @EntityGraph(attributePaths = {
            "cliente",
            "items",
            "items.producto"
    })
    Optional<Pedido> findById(Integer id);
}