package com.Api.demo.service;

import com.Api.demo.dto.PedidoLineaResponseDTO;
import com.Api.demo.dto.PedidoResponseDTO;
import com.Api.demo.exception.ResourceNotFoundException;
import com.Api.demo.model.*;
import com.Api.demo.repository.CarritoItemRepository;
import com.Api.demo.repository.PedidoRepository;
import com.Api.demo.repository.ProductoRepository;
import com.Api.demo.repository.UsuarioRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final CarritoItemRepository carritoItemRepository;
    private final UsuarioRepository usuarioRepository;
    private final ProductoRepository productoRepository;

    public PedidoService(PedidoRepository pedidoRepository,
                         CarritoItemRepository carritoItemRepository,
                         UsuarioRepository usuarioRepository,
                         ProductoRepository productoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.carritoItemRepository = carritoItemRepository;
        this.usuarioRepository = usuarioRepository;
        this.productoRepository = productoRepository;
    }

    public PedidoResponseDTO crearDesdeCarrito() {
        Usuario usuario = getUsuarioActual();
        List<CarritoItem> carrito = carritoItemRepository.findByUsuario_IdOrderByIdAsc(usuario.getId());

        if (carrito.isEmpty()) {
            throw new IllegalArgumentException("El carrito está vacío");
        }

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setEstado(Pedido.EstadoPedido.CONFIRMADO);
        pedido.setDireccionEnvio(
                usuario.getDireccion() != null && !usuario.getDireccion().isBlank()
                        ? usuario.getDireccion()
                        : "Sin dirección registrada"
        );

        BigDecimal totalPedido = BigDecimal.ZERO;

        for (CarritoItem ci : carrito) {
            Producto p = ci.getProducto();
            if (!Boolean.TRUE.equals(p.getActivo())) {
                throw new IllegalArgumentException("Producto no disponible: " + p.getNombre());
            }
            if (ci.getCantidad() > p.getStock()) {
                throw new IllegalArgumentException("Stock insuficiente para: " + p.getNombre());
            }

            BigDecimal subtotal = p.getPrecio().multiply(BigDecimal.valueOf(ci.getCantidad()));

            PedidoItem linea = new PedidoItem();
            linea.setPedido(pedido);
            linea.setProducto(p);
            linea.setCantidad(ci.getCantidad());
            linea.setPrecioUnitario(p.getPrecio());
            pedido.getItems().add(linea);

            p.setStock(p.getStock() - ci.getCantidad());
            productoRepository.save(p);

            totalPedido = totalPedido.add(subtotal);
        }

        pedido.setTotal(totalPedido);
        Pedido guardado = pedidoRepository.save(pedido);

        carritoItemRepository.deleteByUsuario_Id(usuario.getId());

        return toResponse(guardado, true);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> listarMisPedidos() {
        Usuario usuario = getUsuarioActual();
        return pedidoRepository.findByUsuario_IdOrderByFechaPedidoDesc(usuario.getId())
                .stream()
                .map(p -> toResponse(p, false))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> listarTodos() {
        requireAdmin();
        return pedidoRepository.findAll().stream()
                .sorted((a, b) -> b.getFechaPedido().compareTo(a.getFechaPedido()))
                .map(p -> toResponse(p, false))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PedidoResponseDTO obtenerPorId(Long id) {
        Usuario usuario = getUsuarioActual();
        Pedido pedido;
        if (isAdmin()) {
            pedido = pedidoRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Pedido", id));
        } else {
            pedido = pedidoRepository.findByIdAndUsuario_Id(id, usuario.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Pedido", id));
        }
        return toResponse(pedido, true);
    }

    private Usuario getUsuarioActual() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
    }

    private boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    private void requireAdmin() {
        if (!isAdmin()) {
            throw new AccessDeniedException("Solo ADMIN puede ver todos los pedidos");
        }
    }

    private PedidoResponseDTO toResponse(Pedido p, boolean conItems) {
        PedidoResponseDTO dto = new PedidoResponseDTO();
        dto.setId(p.getId());
        dto.setUsuarioId(p.getUsuario().getId());
        dto.setUsuarioEmail(p.getUsuario().getEmail());
        dto.setTotal(p.getTotal());
        dto.setEstado(p.getEstado().name());
        dto.setDireccionEnvio(p.getDireccionEnvio());
        dto.setFechaPedido(p.getFechaPedido());
        dto.setFechaActualizacion(p.getFechaActualizacion());
        if (conItems) {
            dto.setItems(p.getItems().stream().map(this::toLinea).collect(Collectors.toList()));
        } else {
            dto.setItems(Collections.emptyList());
        }
        return dto;
    }

    private PedidoLineaResponseDTO toLinea(PedidoItem item) {
        BigDecimal subtotal = item.getPrecioUnitario()
                .multiply(BigDecimal.valueOf(item.getCantidad()));
        return new PedidoLineaResponseDTO(
                item.getId(),
                item.getProducto().getId(),
                item.getProducto().getNombre(),
                item.getCantidad(),
                item.getPrecioUnitario(),
                subtotal
        );
    }
}