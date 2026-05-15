package com.calzadosdlopez.calzados_api.infrastructure.persistence;

import com.calzadosdlopez.calzados_api.domain.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Integer> {
    
    // Este método es el que permite que el Service funcione
    Optional<Cliente> findByNumeroDocumento(String numeroDocumento);
    
    boolean existsByNumeroDocumento(String numeroDocumento);
}