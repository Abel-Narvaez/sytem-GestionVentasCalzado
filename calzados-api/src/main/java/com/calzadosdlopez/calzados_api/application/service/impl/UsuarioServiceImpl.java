package com.calzadosdlopez.calzados_api.application.service.impl;

import com.calzadosdlopez.calzados_api.application.service.ITokenRevocadoService;
import com.calzadosdlopez.calzados_api.application.service.IUsuarioService;
import com.calzadosdlopez.calzados_api.domain.entity.Usuario;
import com.calzadosdlopez.calzados_api.domain.exception.BusinessRuleException;
import com.calzadosdlopez.calzados_api.domain.exception.ResourceNotFoundException;
import com.calzadosdlopez.calzados_api.infrastructure.persistence.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements IUsuarioService {

    private final UsuarioRepository     usuarioRepo;
    private final PasswordEncoder       passwordEncoder;
    private final ITokenRevocadoService tokenRevocadoService;

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> listarTodos() {
        return usuarioRepo.findAll();
    }

    @Override
    @Transactional
    public void eliminar(Integer id) {
        Usuario usuario = usuarioRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuario no encontrado con ID: " + id));

        String username = usuario.getUsername();

        // Primero revocamos los tokens del usuario
        // Luego lo eliminamos — el orden importa porque
        // revocarTodosPorUsuario necesita el username
        tokenRevocadoService.revocarTodosPorUsuario(username);
        usuarioRepo.deleteById(id);

        log.info("Usuario eliminado: {}. Tokens revocados.", username);
    }

    @Override
    @Transactional
    public void cambiarEstado(Integer id, boolean habilitado) {
        Usuario usuario = usuarioRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuario no encontrado con ID: " + id));

        if (usuario.isEnabled() == habilitado) {
            String estado = habilitado ? "habilitado" : "deshabilitado";
            throw new BusinessRuleException(
                    "El usuario ya se encuentra " + estado + ".");
        }

        usuario.setEnabled(habilitado);
        usuarioRepo.save(usuario);

        // Al inhabilitar, el isEnabled() = false en isTokenValid()
        // rechaza automáticamente el token en la próxima request
        // No necesitamos blacklist aquí — la BD es la fuente de verdad
        log.info("Usuario {} {}.",
                usuario.getUsername(),
                habilitado ? "habilitado" : "inhabilitado");
    }

    @Override
    @Transactional
    public void actualizarPassword(Integer id, String nuevaPassword) {
        if (nuevaPassword == null || nuevaPassword.isBlank()) {
            throw new BusinessRuleException(
                    "La nueva contraseña no puede estar vacía.");
        }
        if (nuevaPassword.length() < 6) {
            throw new BusinessRuleException(
                    "La contraseña debe tener al menos 6 caracteres.");
        }

        Usuario usuario = usuarioRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuario no encontrado con ID: " + id));

        usuario.setPassword(passwordEncoder.encode(nuevaPassword));
        usuarioRepo.save(usuario);

        log.info("Contraseña actualizada para usuario: {}", usuario.getUsername());
    }
}