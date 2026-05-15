package com.calzadosdlopez.calzados_api.application.dto.response;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ItemPedidoResponseDTO {

    // modeloProducto no existe en ItemPedido directamente:
    // se mapea manualmente en PedidoServiceImpl desde item.getProducto().getModelo().
    private String modeloProducto;

    private Integer cantidadDocenas;

    // CORRECCIÓN: era Double "precioUnitario" — la entidad usa BigDecimal "precioMomento".
    // Nombre y tipo alineados con el campo de la entidad.
    private BigDecimal precioMomento;

    // subtotal no existe en la entidad; se calcula en el service
    // como precioMomento * cantidadDocenas.
    private BigDecimal subtotal;
}

