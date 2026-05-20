package com.calzadosdlopez.calzados_api.infrastructure.controller;

import com.calzadosdlopez.calzados_api.application.dto.request.CambiarPasswordRequest;
import com.calzadosdlopez.calzados_api.application.dto.response.UsuarioResponseDTO;
import com.calzadosdlopez.calzados_api.application.service.IUsuarioService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final IUsuarioService usuarioService;
    private final ModelMapper     modelMapper;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UsuarioResponseDTO>> listarTodos() {
        List<UsuarioResponseDTO> lista = usuarioService.listarTodos().stream()
            .map(u -> {
                UsuarioResponseDTO dto = new UsuarioResponseDTO();
                dto.setId(u.getId());
                dto.setUsername(u.getUsername());
                dto.setRole(u.getRole().name());
                return dto;
            })
            .collect(Collectors.toList());
        return ResponseEntity.ok(lista);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        usuarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/password")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> cambiarPassword(
            @PathVariable Integer id,
            @Valid @RequestBody CambiarPasswordRequest request) {
        usuarioService.actualizarPassword(id, request.getNuevaPassword());
        return ResponseEntity.ok().build();
    }
}
