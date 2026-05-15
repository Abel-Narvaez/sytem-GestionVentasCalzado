package com.calzadosdlopez.calzados_api.application.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ItemPedidoRequestDTO {

    @NotNull(message = "El ID del producto es obligatorio")
    private Integer idProducto;

    // CORRECCIÓN: solo tenía @Min(1), que Bean Validation ignora cuando el valor es null.
    // Sin @NotNull, un ítem con cantidadDocenas=null pasaba la validación y llegaba al
    // service donde new BigDecimal(null) lanzaba NullPointerException.
    @NotNull(message = "La cantidad de docenas es obligatoria")
    @Min(value = 1, message = "La cantidad mínima es 1 docena")
    private Integer cantidadDocenas;
}