package com.calzadosdlopez.calzados_api.application.dto.request;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PedidoRequestDTO {

    @NotNull(message = "Debe seleccionar un cliente")
    private Integer clienteId;

    @NotNull(message = "El adelanto es obligatorio")
    private BigDecimal adelantoPago;
    
	 // Opcional — el vendedor puede agregar notas sobre el pedido
	 // talla, color, personalización, instrucciones especiales, etc.
	 @Size(max = 500, message = "El comentario no puede superar los 500 caracteres")
	 private String comentario;

    // CORRECCIÓN: @FutureOrPresent sin @NotNull es ignorado por Bean Validation
    // cuando el valor es null, permitiendo crear pedidos sin fecha de entrega.
    // Con @NotNull, el campo es obligatorio y además no puede ser en el pasado.
    @NotNull(message = "La fecha de entrega es obligatoria")
    @FutureOrPresent(message = "La fecha de entrega no puede ser en el pasado")
    private LocalDateTime fechaEntregaPactada;

    @NotNull(message = "La lista de ítems no puede ser nula")
    @NotEmpty(message = "El pedido debe tener al menos un ítem")
    @Valid
    private List<ItemPedidoRequestDTO> items;
}

