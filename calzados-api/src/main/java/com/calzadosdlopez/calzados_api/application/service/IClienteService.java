package com.calzadosdlopez.calzados_api.application.service;


import java.util.List;

import com.calzadosdlopez.calzados_api.application.dto.request.ClienteRequestDTO;
import com.calzadosdlopez.calzados_api.application.dto.response.ClienteResponseDTO;

public interface IClienteService {
    List<ClienteResponseDTO> listarTodos();
    ClienteResponseDTO obtenerPorId(Integer id);
    // Nuevo método para buscar por DNI o RUC unificado
    ClienteResponseDTO obtenerPorNumeroDocumento(String numeroDocumento); 
    ClienteResponseDTO registrar(ClienteRequestDTO dto);
    ClienteResponseDTO actualizar(Integer id, ClienteRequestDTO dto);
    void eliminar(Integer id);
}