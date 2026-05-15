package com.calzadosdlopez.calzados_api.domain.entity;

// CORRECCIÓN: se eliminó el valor CLIENTE.
// Estaba declarado pero no se usaba en ningún @PreAuthorize ni en SecurityConfig.
// Un usuario registrado con rol CLIENTE no podía acceder a ningún endpoint,
// generando un caso muerto que confundía la lógica de seguridad.
// Si en el futuro se necesita el rol CLIENTE, debe definirse también
// qué rutas puede acceder en SecurityConfig.
public enum Role {
    ADMIN,
    VENDEDOR
}

