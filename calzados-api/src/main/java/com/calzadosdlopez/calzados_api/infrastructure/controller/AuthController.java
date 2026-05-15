package com.calzadosdlopez.calzados_api.infrastructure.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.calzadosdlopez.calzados_api.application.dto.request.AuthenticationRequest;
import com.calzadosdlopez.calzados_api.application.dto.request.RegisterRequest;
import com.calzadosdlopez.calzados_api.application.dto.response.AuthenticationResponse;
import com.calzadosdlopez.calzados_api.application.service.IAuthService;
import com.calzadosdlopez.calzados_api.domain.exception.BusinessRuleException;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final IAuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthenticationResponse> register(
            @Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> authenticate(
            @Valid @RequestBody AuthenticationRequest request) {
        return ResponseEntity.ok(authService.authenticate(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @RequestHeader("Authorization") String authHeader) {

        // Verificamos que el header tenga el formato correcto
        // Aunque el filtro JWT ya lo verificó, es buena práctica
        // no asumir nada en el controller
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new BusinessRuleException("Token no proporcionado o formato inválido.");
        }

        // Removemos el "Bearer " y pasamos solo el token al service
        String token = authHeader.substring(7);
        authService.logout(token);

        // 204 No Content — operación exitosa sin cuerpo de respuesta
        // Es el código semánticamente correcto para logout
        return ResponseEntity.noContent().build();
    }
}