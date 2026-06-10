package com.Api.demo.service;

import com.Api.demo.dto.*;
import com.Api.demo.exception.ResourceNotFoundException;
import com.Api.demo.model.CarritoItem;
import com.Api.demo.model.Producto;
import com.Api.demo.model.Usuario;
import com.Api.demo.repository.CarritoItemRepository;
import com.Api.demo.repository.ProductoRepository;
import com.Api.demo.repository.UsuarioRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CarritoService {

    private final CarritoItemRepository carritoItemRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;

    public CarritoService(CarritoItemRepository carritoItemRepository,
                          UsuarioRepository usuarioRepository,
                          ProductoRepository productoRepository) {
        this.carritoItemRepository = carritoItemRepository;
        this.usuarioRepository = usuarioRepository;
        this.productoRepository = productoRepository;
    }

    @Transactional(readOnly = true)
    public CarritoResponseDTO getMiCarrito() {
        Usuario usuario = getUsuarioActual();
        List<CarritoItem> items = carritoItemRepository.findByUsuario_IdOrderByIdAsc(usuario.getId());
        return toCarritoResponse(items);
    }

    public CarritoLineaResponseDTO agregarItem(CarritoItemRequestDTO request) {
        Usuario usuario = getUsuarioActual();
        Producto producto = productoRepository.findById(request.getProductoId())
                .orElseThrow(() -> new ResourceNotFoundException("Producto", request.getProductoId()));

        if (!Boolean.TRUE.equals(producto.getActivo())) {
            throw new IllegalArgumentException("El producto no está disponible");
        }
        if (request.getCantidad() > producto.getStock()) {
            throw new IllegalArgumentException("Cantidad mayor al stock disponible");
        }

        CarritoItem item = carritoItemRepository
                .findByUsuario_IdAndProducto_Id(usuario.getId(), producto.getId())
                .orElse(null);

        if (item == null) {
            item = new CarritoItem();
            item.setUsuario(usuario);
            item.setProducto(producto);
            item.setCantidad(request.getCantidad());
        } else {
            int nuevaCantidad = item.getCantidad() + request.getCantidad();
            if (nuevaCantidad > producto.getStock()) {
                throw new IllegalArgumentException("Cantidad mayor al stock disponible");
            }
            item.setCantidad(nuevaCantidad);
        }

        return toLineaResponse(carritoItemRepository.save(item));
    }

    public CarritoLineaResponseDTO actualizarCantidad(Long itemId, CarritoCantidadRequestDTO request) {
        Usuario usuario = getUsuarioActual();
        CarritoItem item = carritoItemRepository.findByIdAndUsuario_Id(itemId, usuario.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Item de carrito", itemId));

        Producto producto = item.getProducto();
        if (request.getCantidad() > producto.getStock()) {
            throw new IllegalArgumentException("Cantidad mayor al stock disponible");
        }

        item.setCantidad(request.getCantidad());
        return toLineaResponse(carritoItemRepository.save(item));
    }

    public void eliminarItem(Long itemId) {
        Usuario usuario = getUsuarioActual();
        CarritoItem item = carritoItemRepository.findByIdAndUsuario_Id(itemId, usuario.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Item de carrito", itemId));
        carritoItemRepository.delete(item);
    }

    public void vaciarCarrito() {
        Usuario usuario = getUsuarioActual();
        carritoItemRepository.deleteByUsuario_Id(usuario.getId());
    }

    private Usuario getUsuarioActual() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
    }

    private CarritoResponseDTO toCarritoResponse(List<CarritoItem> items) {
        List<CarritoLineaResponseDTO> lineas = items.stream()
                .map(this::toLineaResponse)
                .collect(Collectors.toList());

        int totalItems = lineas.stream().mapToInt(CarritoLineaResponseDTO::getCantidad).sum();
        BigDecimal total = lineas.stream()
                .map(CarritoLineaResponseDTO::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CarritoResponseDTO(lineas, totalItems, total);
    }

    private CarritoLineaResponseDTO toLineaResponse(CarritoItem item) {
        Producto p = item.getProducto();
        BigDecimal subtotal = p.getPrecio().multiply(BigDecimal.valueOf(item.getCantidad()));
        return new CarritoLineaResponseDTO(
                item.getId(),
                p.getId(),
                p.getNombre(),
                p.getImagenUrl(),
                p.getPrecio(),
                item.getCantidad(),
                subtotal,
                p.getStock()
        );
    }
}