package com.calzadosdlopez.calzados_api.domain.exception.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
// CORRECCIÓN: faltaba @NoArgsConstructor. Jackson necesita el constructor vacío
// para deserializar. Sin él, cualquier test o cliente que intente leer el JSON
// de error como objeto falla con un MismatchedInputException.
@NoArgsConstructor
public class ErrorResponse {
    private String codigo;
    private String mensaje;
    private int status;
    private LocalDateTime timestamp;
}
