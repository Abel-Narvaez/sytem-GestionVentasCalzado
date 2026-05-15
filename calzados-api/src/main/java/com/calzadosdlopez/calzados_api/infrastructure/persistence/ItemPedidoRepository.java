package com.calzadosdlopez.calzados_api.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.calzadosdlopez.calzados_api.domain.entity.ItemPedido;

@Repository
public interface ItemPedidoRepository extends JpaRepository<ItemPedido, Integer> {

    // CORRECCIÓN: ProductoServiceImpl.eliminar no verificaba si el producto tenía
    // ítems de pedido asociados antes de intentar borrarlo.
    // La BD lanzaba una FK violation (DataIntegrityViolationException) con un 409 genérico.
    // Con este método, el service puede detectarlo antes y retornar un mensaje claro.
    boolean existsByProducto_IdProducto(Integer idProducto);
}
