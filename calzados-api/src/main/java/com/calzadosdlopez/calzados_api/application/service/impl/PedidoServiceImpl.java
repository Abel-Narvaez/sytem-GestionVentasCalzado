package com.calzadosdlopez.calzados_api.application.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.calzadosdlopez.calzados_api.application.dto.request.ItemPedidoRequestDTO;
import com.calzadosdlopez.calzados_api.application.dto.request.PedidoRequestDTO;
import com.calzadosdlopez.calzados_api.application.dto.response.ItemPedidoResponseDTO;
import com.calzadosdlopez.calzados_api.application.dto.response.PedidoResponseDTO;
import com.calzadosdlopez.calzados_api.application.service.IPedidoService;
import com.calzadosdlopez.calzados_api.domain.entity.Cliente;
import com.calzadosdlopez.calzados_api.domain.entity.EstadoPedido;
import com.calzadosdlopez.calzados_api.domain.entity.ItemPedido;
import com.calzadosdlopez.calzados_api.domain.entity.Pedido;
import com.calzadosdlopez.calzados_api.domain.entity.Producto;
import com.calzadosdlopez.calzados_api.domain.entity.Usuario;
import com.calzadosdlopez.calzados_api.domain.exception.BusinessRuleException;
import com.calzadosdlopez.calzados_api.domain.exception.ResourceNotFoundException;
import com.calzadosdlopez.calzados_api.domain.service.PedidoValidator;
import com.calzadosdlopez.calzados_api.infrastructure.persistence.ClienteRepository;
import com.calzadosdlopez.calzados_api.infrastructure.persistence.PedidoRepository;
import com.calzadosdlopez.calzados_api.infrastructure.persistence.ProductoRepository;
import com.calzadosdlopez.calzados_api.infrastructure.persistence.UsuarioRepository;
import org.modelmapper.ModelMapper;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PedidoServiceImpl implements IPedidoService {

    private final PedidoRepository   pedidoRepo;
    private final ClienteRepository  clienteRepo;
    private final ProductoRepository productoRepo;
    private final ModelMapper        modelMapper;
    private final PedidoValidator    pedidoValidator;
    private final UsuarioRepository  usuarioRepo;

    @Override
    @Transactional
    public PedidoResponseDTO registrar(PedidoRequestDTO dto) {

        // Validar productos duplicados
        Set<Integer> vistos = new HashSet<>();
        for (ItemPedidoRequestDTO item : dto.getItems()) {
            if (!vistos.add(item.getIdProducto())) {
                throw new BusinessRuleException(
                        "El producto con ID " + item.getIdProducto()
                                + " aparece más de una vez en el pedido. "
                                + "Combine las cantidades en un único ítem.");
            }
        }

        Cliente cliente = clienteRepo.findById(dto.getClienteId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cliente no encontrado con ID: " + dto.getClienteId()));

        // Extraer usuario autenticado del token JWT
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String usernameActual = auth.getName();
        Usuario usuarioActual = usuarioRepo.findByUsername(usernameActual)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuario autenticado no encontrado: " + usernameActual));

        Pedido pedido = Pedido.builder()
                .cliente(cliente)
                .fechaRegistro(LocalDateTime.now())
                .fechaEntregaPactada(dto.getFechaEntregaPactada())
                .estado(EstadoPedido.PENDIENTE)
                .adelantoPago(dto.getAdelantoPago())
                .registradoPor(usuarioActual)
                .comentario(dto.getComentario())
                .items(new ArrayList<>())
                .build();

        BigDecimal costoTotalAcumulado = BigDecimal.ZERO;

        for (ItemPedidoRequestDTO itemDto : dto.getItems()) {
            Producto producto = productoRepo.findById(itemDto.getIdProducto())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Producto no encontrado con ID: " + itemDto.getIdProducto()));

            if (producto.getStock() < itemDto.getCantidadDocenas()) {
                throw new BusinessRuleException(
                        "Stock insuficiente para el modelo '" + producto.getModelo()
                                + "'. Disponible: " + producto.getStock()
                                + " docena(s), solicitado: " + itemDto.getCantidadDocenas());
            }

            BigDecimal cantidad = new BigDecimal(itemDto.getCantidadDocenas());
            costoTotalAcumulado = costoTotalAcumulado.add(
                    producto.getPrecioDocena().multiply(cantidad));

            pedido.getItems().add(ItemPedido.builder()
                    .producto(producto)
                    .cantidadDocenas(itemDto.getCantidadDocenas())
                    .precioMomento(producto.getPrecioDocena())
                    .pedido(pedido)
                    .build());

            producto.setStock(producto.getStock() - itemDto.getCantidadDocenas());
        }

        costoTotalAcumulado = costoTotalAcumulado.setScale(2, RoundingMode.HALF_UP);
        pedido.setCostoTotal(costoTotalAcumulado);

        pedidoValidator.validarRequisitosClienteNuevo(
                cliente.esNuevo(),
                costoTotalAcumulado,
                dto.getAdelantoPago()
        );

        return convertToResponseDTO(pedidoRepo.save(pedido));
    }

    @Override
    @Transactional
    public PedidoResponseDTO actualizarEstado(Integer idPedido, String nuevoEstadoStr) {
        Pedido pedido = pedidoRepo.findById(idPedido)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Pedido no encontrado con ID: " + idPedido));

        // Validar que el usuario tiene permiso para modificar este pedido
        validarAcceso(pedido);

        EstadoPedido nuevoEstado;
        try {
            nuevoEstado = EstadoPedido.valueOf(nuevoEstadoStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessRuleException(
                    "Estado inválido: '" + nuevoEstadoStr + "'. Estados válidos: "
                            + Arrays.toString(EstadoPedido.values()));
        }

        pedidoValidator.validarTransicion(pedido.getEstado(), nuevoEstado);
        pedido.setEstado(nuevoEstado);

        if (nuevoEstado == EstadoPedido.ENTREGADO) {
            Cliente cliente = pedido.getCliente();
            cliente.registrarEntrega();
            clienteRepo.save(cliente);
        }

        if (nuevoEstado == EstadoPedido.ANULADO) {
            for (ItemPedido item : pedido.getItems()) {
                Producto producto = item.getProducto();
                producto.setStock(producto.getStock() + item.getCantidadDocenas());
                productoRepo.save(producto);
            }
        }

        return convertToResponseDTO(pedidoRepo.save(pedido));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> listarPedidosPorEstado(String estadoStr) {
        EstadoPedido estado;
        try {
            estado = EstadoPedido.valueOf(estadoStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessRuleException(
                    "Estado inválido: '" + estadoStr + "'. Estados válidos: "
                            + Arrays.toString(EstadoPedido.values()));
        }

        return pedidoRepo.findAllByEstado(estado).stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> listarTodos() {
        return pedidoRepo.findAll().stream()
                .map(this::convertToResponseDTO)
                .collect(Collectors.toList());
    }

    // ─── Validación de acceso ─────────────────────────────────────────────────

    private void validarAcceso(Pedido pedido) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String usernameActual = auth.getName();
        String roleActual     = auth.getAuthorities().stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .orElse("");

        boolean esAdmin   = roleActual.equals("ROLE_ADMIN");
        boolean esCreador = pedido.getRegistradoPor() != null &&
                pedido.getRegistradoPor().getUsername().equals(usernameActual);

        if (!esAdmin && !esCreador) {
            throw new BusinessRuleException(
                    "No tienes permiso para modificar este pedido."
            );
        }
    }

    // ─── Conversión usando ModelMapper ────────────────────────────────────────

    private PedidoResponseDTO convertToResponseDTO(Pedido pedido) {
        PedidoResponseDTO response = modelMapper.map(pedido, PedidoResponseDTO.class);

        if (pedido.getCliente() != null) {
            response.setNombreCliente(pedido.getCliente().getNombre());
            response.setAdelantoRequerido(pedidoValidator.calcularAdelantoRequerido(
                    pedido.getCostoTotal(),
                    pedido.getCliente().esNuevo()
            ));
        }

        if (pedido.getRegistradoPor() != null) {
            response.setRegistradoPor(pedido.getRegistradoPor().getUsername());
        }

        response.setComentario(pedido.getComentario());

        if (pedido.getItems() != null) {
            List<ItemPedidoResponseDTO> detalles = pedido.getItems().stream()
                    .map(item -> {
                        ItemPedidoResponseDTO itemDto = modelMapper.map(item, ItemPedidoResponseDTO.class);
                        BigDecimal cantidad = new BigDecimal(item.getCantidadDocenas());
                        BigDecimal subtotal = item.getPrecioMomento() != null
                                ? item.getPrecioMomento().multiply(cantidad).setScale(2, RoundingMode.HALF_UP)
                                : BigDecimal.ZERO;
                        itemDto.setSubtotal(subtotal);
                        if (item.getProducto() != null) {
                            itemDto.setModeloProducto(item.getProducto().getModelo());
                        }
                        return itemDto;
                    })
                    .collect(Collectors.toList());
            response.setDetalles(detalles);
        }

        return response;
    }
}