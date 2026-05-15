package com.calzadosdlopez.calzados_api.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ClienteRequestDTO {

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @NotNull(message = "El tipo de documento es obligatorio")
    private String tipoDocumento; // "DNI" o "RUC"

    @NotBlank(message = "El número de documento es obligatorio")
    @Size(min = 8, max = 11, message = "El documento debe tener entre 8 y 11 dígitos")
    private String numeroDocumento;

    private String telefono;

}