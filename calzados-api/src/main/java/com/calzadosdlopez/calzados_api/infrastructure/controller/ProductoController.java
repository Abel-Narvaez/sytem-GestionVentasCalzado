package com.calzadosdlopez.calzados_api.infrastructure.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.calzadosdlopez.calzados_api.application.dto.request.ProductoRequestDTO;
import com.calzadosdlopez.calzados_api.application.dto.response.ProductoResponseDTO;
import com.calzadosdlopez.calzados_api.application.service.IProductoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final IProductoService productoService;

    // POST /api/v1/productos — solo ADMIN puede crear productos
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductoResponseDTO> registrar(
            @Valid @RequestBody ProductoRequestDTO request) {
        return new ResponseEntity<>(productoService.registrar(request), HttpStatus.CREATED);
    }

    // CORRECCIÓN: antes era @PreAuthorize("hasAnyRole('ADMIN','VENDEDOR','USER')")
    // pero SecurityConfig bloqueaba /api/v1/productos/** a todo el que no fuera ADMIN,
    // impidiendo que el VENDEDOR llegara siquiera al @PreAuthorize.
    // Solución: alinear ambas capas — ADMIN y VENDEDOR en SecurityConfig y aquí.
    // El rol USER tampoco existe en el enum Role — eliminado.
    // GET /api/v1/productos — ADMIN y VENDEDOR pueden ver el catálogo
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    public ResponseEntity<List<ProductoResponseDTO>> listar() {
        return ResponseEntity.ok(productoService.listarCatalogo());
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    public ResponseEntity<ProductoResponseDTO> obtenerPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(productoService.obtenerPorId(id));
    }

    // PUT /api/v1/productos/{id} — solo ADMIN
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductoResponseDTO> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody ProductoRequestDTO request) {
        return ResponseEntity.ok(productoService.actualizar(id, request));
    }

    // CORRECCIÓN: actualizarPrecio() existía en la interfaz y en la implementación
    // (antes era TODO, ahora implementado) pero no tenía endpoint HTTP.
    // PATCH /api/v1/productos/{id}/precio?nuevoPrecio=850.00 — solo ADMIN
    @PatchMapping("/{id}/precio")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductoResponseDTO> actualizarPrecio(
            @PathVariable Integer id,
            @RequestParam BigDecimal nuevoPrecio) {
        return ResponseEntity.ok(productoService.actualizarPrecio(id, nuevoPrecio));
    }

    // DELETE /api/v1/productos/{id} — solo ADMIN
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}

