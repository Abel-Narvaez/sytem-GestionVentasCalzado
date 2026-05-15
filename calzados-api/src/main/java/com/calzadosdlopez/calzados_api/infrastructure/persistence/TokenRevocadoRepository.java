package com.calzadosdlopez.calzados_api.infrastructure.persistence;

import com.calzadosdlopez.calzados_api.domain.entity.TokenRevocado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface TokenRevocadoRepository extends JpaRepository<TokenRevocado, Long> {

    // Verifica si existe un token con ese JTI en la blacklist
    // Se llama en CADA request — debe ser rapidísimo gracias al índice
    boolean existsByJti(String jti);

    // Busca todos los tokens activos de un usuario
    // Se usa cuando el ADMIN inhabilita o elimina un usuario
    List<TokenRevocado> findByUsername(String username);

    // Elimina todos los registros cuya expiración ya pasó
    // Se ejecuta automáticamente cada cierto tiempo
    // @Modifying indica que esta query modifica datos (no es solo lectura)
    @Modifying
    @Query("DELETE FROM TokenRevocado t WHERE t.expiracion < :ahora")
    void eliminarExpirados(Instant ahora);
}
