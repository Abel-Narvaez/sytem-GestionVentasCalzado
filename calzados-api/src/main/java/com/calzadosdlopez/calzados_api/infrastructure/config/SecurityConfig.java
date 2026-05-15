package com.calzadosdlopez.calzados_api.infrastructure.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.calzadosdlopez.calzados_api.infrastructure.security.JwtAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final AuthenticationProvider  authenticationProvider;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth

                        // Rutas públicas — no requieren token
                        .requestMatchers("/api/v1/auth/login").permitAll()

                        // Rutas de ADMIN
                        .requestMatchers("/api/v1/auth/register").hasRole("ADMIN")
                        .requestMatchers("/api/v1/usuarios/**").hasRole("ADMIN")

                        // Rutas de ADMIN y VENDEDOR
                        .requestMatchers("/api/v1/productos/**").hasAnyRole("ADMIN", "VENDEDOR")
                        .requestMatchers("/api/v1/pedidos/**").hasAnyRole("ADMIN", "VENDEDOR")
                        .requestMatchers("/api/v1/clientes/**").hasAnyRole("ADMIN", "VENDEDOR")

                        // Logout requiere cualquier usuario autenticado
                        // No importa el rol — cualquiera puede cerrar su propia sesión
                        .requestMatchers("/api/v1/auth/logout").authenticated()

                        .anyRequest().authenticated()
                )
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider)
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}