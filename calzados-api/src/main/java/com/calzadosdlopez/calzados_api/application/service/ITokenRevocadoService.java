package com.calzadosdlopez.calzados_api.application.service;

import java.time.Instant;

public interface ITokenRevocadoService {

    // Revoca un token específico por su JTI
    // Se llama al hacer logout
    void revocar(String jti, String username, Instant expiracion);

    // Verifica si un token está revocado
    // Se llama en cada request desde el filtro JWT
    boolean estaRevocado(String jti);

    // Revoca todos los tokens de un usuario
    // Se llama al inhabilitar o eliminar un usuario
    void revocarTodosPorUsuario(String username);

    // Elimina registros expirados de la tabla
    // Se llama desde la tarea programada
    void limpiarExpirados();
}
