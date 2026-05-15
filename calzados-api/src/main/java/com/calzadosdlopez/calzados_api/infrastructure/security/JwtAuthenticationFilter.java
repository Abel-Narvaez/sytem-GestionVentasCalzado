package com.calzadosdlopez.calzados_api.infrastructure.security;

import java.io.IOException;

import com.calzadosdlopez.calzados_api.application.service.ITokenRevocadoService;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService              jwtService;
    private final UserDetailsService      userDetailsService;
    private final ITokenRevocadoService   tokenRevocadoService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        final String jwt = authHeader.substring(7);

        try {
            final String username = jwtService.extractUsername(jwt);
            final String jti      = jwtService.extractJti(jwt);

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // VERIFICACIÓN 1 — ¿El JTI está en la blacklist?
                // Lo hacemos antes de cargar el usuario para fallar rápido
                // si el token fue explícitamente revocado por logout
                if (tokenRevocadoService.estaRevocado(jti)) {
                    escribirError(response,
                            "TOKEN_REVOCADO",
                            "El token ha sido revocado. Inicia sesión nuevamente.");
                    return;
                }

                // VERIFICACIÓN 2 — Cargar usuario y validar token completo
                // isTokenValid verifica: username, expiración e isEnabled()
                // Si el usuario fue inhabilitado, isEnabled() = false → rechazado
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                if (jwtService.isTokenValid(jwt, userDetails)) {
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails, null, userDetails.getAuthorities());
                    authToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                } else {
                    // Token estructuralmente válido pero usuario inhabilitado
                    // o username no coincide — rechazamos silenciosamente
                    escribirError(response,
                            "TOKEN_INVALIDO",
                            "Token inválido o usuario inhabilitado.");
                    return;
                }
            }

            filterChain.doFilter(request, response);

        } catch (JwtException ex) {
            escribirError(response, "TOKEN_INVALIDO",
                    "Token inválido o expirado.");
        }
    }

    // Extrae la escritura del error para no repetir código
    // Nota que el mensaje es genérico — no exponemos detalles internos
    private void escribirError(HttpServletResponse response,
                               String codigo,
                               String mensaje) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(
                "{\"codigo\":\"" + codigo + "\"," +
                        "\"mensaje\":\"" + mensaje + "\"," +
                        "\"status\":401}"
        );
    }
}