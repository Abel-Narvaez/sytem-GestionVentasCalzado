package com.calzadosdlopez.calzados_api.application.service;

import java.math.BigDecimal;
import java.util.List;

import com.calzadosdlopez.calzados_api.application.dto.request.ProductoRequestDTO;
import com.calzadosdlopez.calzados_api.application.dto.response.ProductoResponseDTO;

public interface IProductoService {

    List<ProductoResponseDTO> listarCatalogo();

    ProductoResponseDTO registrar(ProductoRequestDTO request);

    // CORRECCIÓN: era Double nuevoPrecio — violaba el estándar BigDecimal del proyecto
    // y era inconsistente con la entidad Producto.precioDocena (BigDecimal).
    ProductoResponseDTO actualizarPrecio(Integer id, BigDecimal nuevoPrecio);

    ProductoResponseDTO actualizar(Integer id, ProductoRequestDTO request);

    void eliminar(Integer id);
    
    ProductoResponseDTO obtenerPorId(Integer id);
}