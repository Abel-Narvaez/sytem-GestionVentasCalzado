package com.calzadosdlopez.calzados_api.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.calzadosdlopez.calzados_api.domain.entity.Usuario;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByUsername(String username);

    // CORRECCIÓN: AuthService.register() necesita verificar si el username ya existe
    // antes de intentar guardar. Sin esto, un username duplicado llega hasta la BD
    // y lanza DataIntegrityViolationException (no mapeada → respuesta 500).
    boolean existsByUsername(String username);
}
