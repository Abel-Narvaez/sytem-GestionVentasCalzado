package com.calzadosdlopez.calzados_api.application.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

@Data
public class ProductoRequestDTO {

    // CORRECCIÓN: era "nombre" y "descripcion" — no existen en la entidad Producto.
    // La entidad tiene: modelo, temporada, urlImagen, precioDocena, stock.
    @NotBlank(message = "El modelo del producto es obligatorio")
    private String modelo;

    @NotBlank(message = "La temporada es obligatoria")
    private String temporada;

    @NotBlank(message = "La URL de imagen es obligatoria")
    private String urlImagen;

    @NotNull(message = "El precio por docena es obligatorio")
    @DecimalMin(value = "0.01", inclusive = true, message = "El precio debe ser mayor a 0")
    private BigDecimal precioDocena; // Correcto: BigDecimal, no Double

    @NotNull(message = "El stock inicial es obligatorio")
    @PositiveOrZero(message = "El stock no puede ser negativo")
    private Integer stock;
}

