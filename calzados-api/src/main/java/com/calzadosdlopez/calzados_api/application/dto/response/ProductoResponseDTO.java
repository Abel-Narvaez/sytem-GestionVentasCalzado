package com.calzadosdlopez.calzados_api.application.dto.response;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductoResponseDTO {

    private Integer idProducto;
    private String modelo;
    private String temporada;
    private String urlImagen;

    // CORRECCIÓN: era Double — causa TypeMismatchException con ModelMapper
    // porque la entidad Producto.precioDocena es BigDecimal.
    private BigDecimal precioDocena;

    private Integer stock;
}