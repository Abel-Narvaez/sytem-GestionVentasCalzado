package com.calzadosdlopez.calzados_api.infrastructure.persistence;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.calzadosdlopez.calzados_api.domain.entity.Producto;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {
    // Para filtrar productos por la temporada actual (Regla de negocio)
    List<Producto> findByTemporada(String temporada);
}
