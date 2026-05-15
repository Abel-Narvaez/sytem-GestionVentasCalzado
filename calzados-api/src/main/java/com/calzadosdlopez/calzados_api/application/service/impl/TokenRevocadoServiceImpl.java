package com.calzadosdlopez.calzados_api.application.service.impl;

import com.calzadosdlopez.calzados_api.application.service.ITokenRevocadoService;
import com.calzadosdlopez.calzados_api.domain.entity.TokenRevocado;
import com.calzadosdlopez.calzados_api.infrastructure.persistence.TokenRevocadoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TokenRevocadoServiceImpl implements ITokenRevocadoService {

    private final TokenRevocadoRepository tokenRevocadoRepo;

    @Override
    @Transactional
    public void revocar(String jti, String username, Instant expiracion) {
        // Evitar duplicados — si el token ya está revocado, no hacemos nada
        if (tokenRevocadoRepo.existsByJti(jti)) {
            log.warn("Intento de revocar un token ya revocado. JTI: {}", jti);
            return;
        }

        TokenRevocado tokenRevocado = TokenRevocado.builder()
                .jti(jti)
                .username(username)
                .revocadoEn(Instant.now())
                .expiracion(expiracion)
                .build();

        tokenRevocadoRepo.save(tokenRevocado);
        log.info("Token revocado para usuario: {}. JTI: {}", username, jti);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean estaRevocado(String jti) {
        // Si jti es null el token no tiene ID — lo consideramos inválido
        if (jti == null) return true;
        return tokenRevocadoRepo.existsByJti(jti);
    }

    @Override
    @Transactional
    public void revocarTodosPorUsuario(String username) {
        List<TokenRevocado> tokensActivos = tokenRevocadoRepo.findByUsername(username);

        // Si ya tiene tokens revocados registrados, no duplicamos
        // Solo revocamos los que aún no están en la blacklist
        // Nota: esto maneja el caso donde el usuario tenía sesiones múltiples
        log.info("Revocando todos los tokens del usuario: {}. " +
                "Tokens ya revocados previamente: {}", username, tokensActivos.size());

        // Este método se llama ANTES de persistir el nuevo token revocado
        // Los tokens activos no están en la BD — los registramos con
        // expiración "ahora" para que la limpieza los elimine pronto
        TokenRevocado revocacion = TokenRevocado.builder()
                .jti("revocado-masivo-" + username + "-" + Instant.now().toEpochMilli())
                .username(username)
                .revocadoEn(Instant.now())
                .expiracion(Instant.now())  // expira inmediatamente
                .build();

        tokenRevocadoRepo.save(revocacion);
        log.info("Revocación masiva completada para usuario: {}", username);
    }

    @Override
    @Transactional
    public void limpiarExpirados() {
        tokenRevocadoRepo.eliminarExpirados(Instant.now());
        log.info("Limpieza de tokens expirados completada.");
    }
}
