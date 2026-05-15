package com.calzadosdlopez.calzados_api.application.dto.request;

import com.calzadosdlopez.calzados_api.domain.entity.Role;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RegisterRequest {

    // CORRECCIÓN: ningún campo tenía validación. Un username vacío, password nulo
    // o role nulo llegaban hasta el service y producían NullPointerException al
    // cifrar el password, o insertaban un usuario sin rol en la BD.
    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(min = 3, max = 50, message = "El nombre de usuario debe tener entre 3 y 50 caracteres")
    private String username;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
    private String password;

    @NotNull(message = "El rol es obligatorio (ADMIN o VENDEDOR)")
    private Role role;
}
