package com.calzadosdlopez.calzados_api.application.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.calzadosdlopez.calzados_api.application.dto.request.ProductoRequestDTO;
import com.calzadosdlopez.calzados_api.application.dto.response.ProductoResponseDTO;
import com.calzadosdlopez.calzados_api.application.service.IProductoService;
import com.calzadosdlopez.calzados_api.domain.entity.Producto;
import com.calzadosdlopez.calzados_api.domain.exception.BusinessRuleException;
import com.calzadosdlopez.calzados_api.domain.exception.ResourceNotFoundException;
import com.calzadosdlopez.calzados_api.infrastructure.persistence.ItemPedidoRepository;
import com.calzadosdlopez.calzados_api.infrastructure.persistence.ProductoRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductoServiceImpl implements IProductoService {

    private final ProductoRepository productoRepo;
    private final ModelMapper modelMapper;

    // CORRECCIÓN: inyectado para verificar ítems asociados antes de eliminar.
    private final ItemPedidoRepository itemPedidoRepo;

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponseDTO> listarCatalogo() {
        return productoRepo.findAll().stream()
                .map(p -> modelMapper.map(p, ProductoResponseDTO.class))
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public ProductoResponseDTO obtenerPorId(Integer id) {
        Producto producto = productoRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Producto no encontrado con ID: " + id));
        return modelMapper.map(producto, ProductoResponseDTO.class);
    }

    @Override
    @Transactional
    public ProductoResponseDTO registrar(ProductoRequestDTO request) {
        Producto producto = modelMapper.map(request, Producto.class);
        return modelMapper.map(productoRepo.save(producto), ProductoResponseDTO.class);
    }

    @Override
    @Transactional
    public ProductoResponseDTO actualizar(Integer id, ProductoRequestDTO request) {
        Producto producto = productoRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Producto no encontrado con ID: " + id));

        modelMapper.map(request, producto);
        producto.setIdProducto(id);

        return modelMapper.map(productoRepo.save(producto), ProductoResponseDTO.class);
    }

    @Override
    @Transactional
    public void eliminar(Integer id) {
        if (!productoRepo.existsById(id)) {
            throw new ResourceNotFoundException(
                    "No se puede eliminar. Producto no encontrado con ID: " + id);
        }

        // CORRECCIÓN: antes se intentaba borrar sin verificar dependencias.
        // Si el producto tenía ítems de pedido asociados, la BD lanzaba
        // una FK violation → DataIntegrityViolationException → 409 genérico sin contexto.
        // Ahora se detecta antes y se retorna un 400 con mensaje de negocio claro.
        if (itemPedidoRepo.existsByProducto_IdProducto(id)) {
            throw new BusinessRuleException(
                    "No se puede eliminar el producto con ID " + id
                    + " porque tiene pedidos asociados. Desactive el stock en su lugar.");
        }

        productoRepo.deleteById(id);
    }

    @Override
    @Transactional
    public ProductoResponseDTO actualizarPrecio(Integer id, BigDecimal nuevoPrecio) {
        Producto producto = productoRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Producto no encontrado con ID: " + id));

        if (nuevoPrecio == null || nuevoPrecio.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El nuevo precio debe ser mayor a 0");
        }

        producto.setPrecioDocena(nuevoPrecio.setScale(2, RoundingMode.HALF_UP));

        return modelMapper.map(productoRepo.save(producto), ProductoResponseDTO.class);
    }
}
