package com.calzadosdlopez.calzados_api.application.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthenticationRequest {

    // CORRECCIÓN: sin @NotBlank, un body vacío {} llegaba a
    // authenticationManager.authenticate() con username/password nulos,
    // produciendo una excepción no mapeada en lugar de un 400 claro.
    @NotBlank(message = "El nombre de usuario es obligatorio")
    private String username;

    @NotBlank(message = "La contraseña es obligatoria")
    private String password;
}