package com.calzadosdlopez.calzados_api.infrastructure.controller;

import com.calzadosdlopez.calzados_api.application.dto.response.UsuarioResponseDTO;
import com.calzadosdlopez.calzados_api.application.service.IUsuarioService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final IUsuarioService usuarioService;
    private final ModelMapper     modelMapper;

    @GetMapping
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
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        usuarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/password")
    public ResponseEntity<Void> cambiarPassword(
            @PathVariable Integer id,
            @RequestBody Map<String, String> body) {
        usuarioService.actualizarPassword(id, body.get("nuevaPassword"));
        return ResponseEntity.ok().build();
    }
}
