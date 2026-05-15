package com.calzadosdlopez.calzados_api.application.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClienteResponseDTO {
    private Integer idCliente;
    private String nombre;
    private String tipoDocumento;
    private String numeroDocumento;
    private String telefono;
    private Integer pedidosEntregados;
    private Boolean esNuevo;
}