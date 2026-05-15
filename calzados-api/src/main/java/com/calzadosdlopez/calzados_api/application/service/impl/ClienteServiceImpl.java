package com.calzadosdlopez.calzados_api.application.service.impl;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.calzadosdlopez.calzados_api.application.dto.request.ClienteRequestDTO;
import com.calzadosdlopez.calzados_api.application.dto.response.ClienteResponseDTO;
import com.calzadosdlopez.calzados_api.application.service.IClienteService;
import com.calzadosdlopez.calzados_api.domain.entity.Cliente;
import com.calzadosdlopez.calzados_api.domain.entity.EstadoPedido;
import com.calzadosdlopez.calzados_api.domain.entity.TipoDocumento;
import com.calzadosdlopez.calzados_api.domain.exception.BusinessRuleException;
import com.calzadosdlopez.calzados_api.domain.exception.ResourceNotFoundException;
import com.calzadosdlopez.calzados_api.infrastructure.persistence.ClienteRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClienteServiceImpl implements IClienteService {

    private final ClienteRepository clienteRepo;

    private static final List<EstadoPedido> ESTADOS_ACTIVOS = Arrays.asList(
            EstadoPedido.PENDIENTE,
            EstadoPedido.REGISTRADO,
            EstadoPedido.PAGADO,
            EstadoPedido.EN_PRODUCCION
    );

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponseDTO> listarTodos() {
        return clienteRepo.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponseDTO obtenerPorId(Integer id) {
        Cliente cliente = clienteRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cliente no encontrado con ID: " + id));
        return convertToDTO(cliente);
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponseDTO obtenerPorNumeroDocumento(String numeroDocumento) {
        Cliente cliente = clienteRepo.findByNumeroDocumento(numeroDocumento)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cliente no encontrado con documento: " + numeroDocumento));
        return convertToDTO(cliente);
    }

    @Override
    @Transactional
    public ClienteResponseDTO registrar(ClienteRequestDTO dto) {
        if (clienteRepo.existsByNumeroDocumento(dto.getNumeroDocumento())) {
            throw new BusinessRuleException(
                    "Ya existe un cliente con el documento: " + dto.getNumeroDocumento());
        }

        TipoDocumento tipoDocumento;
        try {
            tipoDocumento = TipoDocumento.valueOf(dto.getTipoDocumento().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessRuleException(
                    "Tipo de documento inválido: " + dto.getTipoDocumento() + ". Use DNI o RUC.");
        }

        if (dto.getNumeroDocumento().length() != tipoDocumento.getLongitud()) {
            throw new BusinessRuleException(
                    "El " + tipoDocumento.name() + " debe tener exactamente "
                    + tipoDocumento.getLongitud() + " dígitos.");
        }

        Cliente cliente = Cliente.builder()
                .nombre(dto.getNombre())
                .tipoDocumento(tipoDocumento)
                .numeroDocumento(dto.getNumeroDocumento())
                .telefono(dto.getTelefono())
                // pedidosEntregados arranca en 0 por @Builder.Default en la entidad
                .build();

        return convertToDTO(clienteRepo.save(cliente));
    }

    @Override
    @Transactional
    public ClienteResponseDTO actualizar(Integer id, ClienteRequestDTO dto) {
        Cliente cliente = clienteRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cliente no encontrado con ID: " + id));

        clienteRepo.findByNumeroDocumento(dto.getNumeroDocumento())
                .ifPresent(existente -> {
                    if (!existente.getIdCliente().equals(id)) {
                        throw new BusinessRuleException(
                                "El documento " + dto.getNumeroDocumento()
                                + " ya está registrado.");
                    }
                });

        cliente.setNombre(dto.getNombre());
        if (dto.getTipoDocumento() != null) {
            try {
                cliente.setTipoDocumento(
                        TipoDocumento.valueOf(dto.getTipoDocumento().toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new BusinessRuleException(
                        "Tipo de documento inválido: " + dto.getTipoDocumento());
            }
        }
        cliente.setNumeroDocumento(dto.getNumeroDocumento());
        cliente.setTelefono(dto.getTelefono());

        return convertToDTO(clienteRepo.save(cliente));
    }

    @Override
    @Transactional
    public void eliminar(Integer id) {
        Cliente cliente = clienteRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cliente no encontrado con ID: " + id));

        if (cliente.getPedidos() != null) {
            boolean tieneActivos = cliente.getPedidos().stream()
                    .anyMatch(p -> ESTADOS_ACTIVOS.contains(p.getEstado()));

            if (tieneActivos) {
                throw new BusinessRuleException(
                        "No se puede eliminar el cliente con ID " + id
                        + " porque tiene pedidos activos (PENDIENTE, REGISTRADO, PAGADO o EN_PRODUCCION)."
                        + " Anule o complete los pedidos antes de eliminar el cliente.");
            }
        }

        clienteRepo.delete(cliente);
    }

    // ─── Conversión manual ────────────────────────────────────────────────────

    private ClienteResponseDTO convertToDTO(Cliente cliente) {
        return ClienteResponseDTO.builder()
                .idCliente(cliente.getIdCliente())
                .nombre(cliente.getNombre())
                .tipoDocumento(cliente.getTipoDocumento().name())
                .numeroDocumento(cliente.getNumeroDocumento())
                .telefono(cliente.getTelefono())
                .pedidosEntregados(cliente.getPedidosEntregados())
                .esNuevo(cliente.esNuevo())
                .build();
    }
}

