package com.calzadosdlopez.calzados_api.application.service.impl;

import com.calzadosdlopez.calzados_api.application.dto.request.AuthenticationRequest;
import com.calzadosdlopez.calzados_api.application.dto.request.RegisterRequest;
import com.calzadosdlopez.calzados_api.application.dto.response.AuthenticationResponse;
import com.calzadosdlopez.calzados_api.application.service.IAuthService;
import com.calzadosdlopez.calzados_api.application.service.ITokenRevocadoService;
import com.calzadosdlopez.calzados_api.domain.entity.Usuario;
import com.calzadosdlopez.calzados_api.domain.exception.BusinessRuleException;
import com.calzadosdlopez.calzados_api.infrastructure.persistence.UsuarioRepository;
import com.calzadosdlopez.calzados_api.infrastructure.security.JwtService;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService implements IAuthService {

    private final UsuarioRepository      repository;
    private final PasswordEncoder        passwordEncoder;
    private final JwtService             jwtService;
    private final AuthenticationManager  authenticationManager;
    private final ITokenRevocadoService  tokenRevocadoService;

    @Override
    public AuthenticationResponse register(RegisterRequest request) {
        if (repository.existsByUsername(request.getUsername())) {
            throw new BusinessRuleException(
                    "El nombre de usuario '" + request.getUsername() + "' ya está registrado.");
        }

        var user = Usuario.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .build();

        repository.save(user);
        var jwtToken = jwtService.generateToken(user);
        return AuthenticationResponse.builder().token(jwtToken).build();
    }

    @Override
    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(), request.getPassword())
        );
        var user = repository.findByUsername(request.getUsername()).orElseThrow();
        var jwtToken = jwtService.generateToken(user);
        return AuthenticationResponse.builder().token(jwtToken).build();
    }

    @Override
    public void logout(String token) {
        // Extraemos los datos que necesitamos del token
        // antes de que el filtro lo invalide
        String jti        = jwtService.extractJti(token);
        String username   = jwtService.extractUsername(token);
        var    expiracion = jwtService.extractExpiracion(token);

        // Registramos el token en la blacklist
        // A partir de este momento cualquier request con este token
        // será rechazada con 401 TOKEN_REVOCADO
        tokenRevocadoService.revocar(jti, username, expiracion);
    }
}