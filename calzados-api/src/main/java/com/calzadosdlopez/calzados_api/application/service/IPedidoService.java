package com.calzadosdlopez.calzados_api.application.service;

import java.util.List;

import com.calzadosdlopez.calzados_api.application.dto.request.PedidoRequestDTO;
import com.calzadosdlopez.calzados_api.application.dto.response.PedidoResponseDTO;

public interface IPedidoService {

    /**
     * Registra un nuevo pedido calculando totales con BigDecimal 
     * y descontando el stock de los productos.
     */
    PedidoResponseDTO registrar(PedidoRequestDTO dto);

    /**
     * Actualiza el estado del pedido validando la transición 
     * mediante el PedidoValidator.
     */
    PedidoResponseDTO actualizarEstado(Integer idPedido, String nuevoEstadoStr);

    /**
     * Retorna una lista de pedidos filtrados por su estado actual.
     */
    List<PedidoResponseDTO> listarPedidosPorEstado(String estado);

    /**
     * Retorna todos los pedidos registrados en el sistema.
     */
    List<PedidoResponseDTO> listarTodos();
}
