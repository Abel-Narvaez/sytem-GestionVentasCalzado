package com.calzadosdlopez.calzados_api.application.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PedidoResponseDTO {

    private Integer idPedido;
    private String nombreCliente;
    private BigDecimal costoTotal;

    // CORRECCIÓN: campo existente pero que nunca se asignaba en convertToResponseDTO().
    // Ahora PedidoServiceImpl lo calcula con PedidoValidator.calcularAdelantoRequerido().
    private BigDecimal adelantoRequerido;

    private BigDecimal adelantoPago;
    private String estado;
    private LocalDateTime fechaRegistro;
    private LocalDateTime fechaEntregaPactada;
    private List<ItemPedidoResponseDTO> detalles;
}
