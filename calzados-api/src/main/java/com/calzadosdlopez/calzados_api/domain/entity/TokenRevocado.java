package com.calzadosdlopez.calzados_api.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "tokens_revocados", indexes = {
    @Index(name = "idx_token_jti", columnList = "jti"),
    @Index(name = "idx_token_username", columnList = "username")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TokenRevocado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Identificador único del token (JWT ID)
    // Es lo que usamos para identificar un token específico
    @Column(nullable = false, unique = true, length = 36)
    private String jti;

    // Username del dueño del token
    // Lo necesitamos para revocar TODOS los tokens de un usuario
    // cuando es inhabilitado o eliminado
    @Column(nullable = false)
    private String username;

    // Cuándo fue revocado — útil para auditoría
    @Column(nullable = false)
    private Instant revocadoEn;

    // Cuándo expira el token original
    // Lo guardamos para poder limpiar la tabla automáticamente
    // Una vez que el token expiró, ya no importa si está revocado
    @Column(nullable = false)
    private Instant expiracion;
}