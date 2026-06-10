package com.Api.demo.service;

import com.Api.demo.model.CarritoItem;
import com.Api.demo.model.Pedido;
import com.Api.demo.model.Producto;
import com.Api.demo.model.Usuario;
import com.Api.demo.repository.CarritoItemRepository;
import com.Api.demo.repository.PedidoRepository;
import com.Api.demo.repository.ProductoRepository;
import com.Api.demo.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * PASO 2 — Prueba unitaria con Mockito.
 *
 * Probamos solo PedidoService. Los repositorios son "falsos" (@Mock) y no tocamos PostgreSQL.
 * SecurityContextHolder se simula porque getUsuarioActual() lee el usuario del contexto de seguridad.
 */
@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private CarritoItemRepository carritoItemRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private PedidoService pedidoService;

    private Usuario cliente;

    @BeforeEach
    void setUp() {
        cliente = new Usuario();
        cliente.setId(1L);
        cliente.setEmail("cliente@test.com");
        cliente.setDireccion("Calle Falsa 123");
    }

    @Test
    @DisplayName("crearDesdeCarrito con carrito vacío lanza IllegalArgumentException")
    void crearDesdeCarrito_carritoVacio_lanzaExcepcion() {
        withUsuarioAutenticado(() -> {
            when(carritoItemRepository.findByUsuario_IdOrderByIdAsc(1L)).thenReturn(List.of());

            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> pedidoService.crearDesdeCarrito()
            );

            assertEquals("El carrito está vacío", ex.getMessage());
            verify(pedidoRepository, never()).save(any());
            verify(carritoItemRepository, never()).deleteByUsuario_Id(anyLong());
        });
    }

    @Test
    @DisplayName("crearDesdeCarrito con ítems crea pedido, descuenta stock y vacía carrito")
    void crearDesdeCarrito_conItems_creaPedidoYVaciaCarrito() {
        withUsuarioAutenticado(() -> {
            Producto producto = new Producto();
            producto.setId(10L);
            producto.setNombre("Teclado");
            producto.setPrecio(new BigDecimal("50.00"));
            producto.setStock(5);
            producto.setActivo(true);

            CarritoItem item = new CarritoItem();
            item.setProducto(producto);
            item.setCantidad(2);

            when(carritoItemRepository.findByUsuario_IdOrderByIdAsc(1L)).thenReturn(List.of(item));
            when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocation -> {
                Pedido pedido = invocation.getArgument(0);
                pedido.setId(99L);
                return pedido;
            });

            var respuesta = pedidoService.crearDesdeCarrito();

            assertEquals(99L, respuesta.getId());
            assertEquals(new BigDecimal("100.00"), respuesta.getTotal());
            assertEquals("CONFIRMADO", respuesta.getEstado());
            assertEquals(1, respuesta.getItems().size());
            assertEquals(3, producto.getStock());

            verify(productoRepository).save(producto);
            verify(carritoItemRepository).deleteByUsuario_Id(1L);
        });
    }

    /** Simula que hay un usuario logueado en Spring Security (sin levantar la API). */
    private void withUsuarioAutenticado(Runnable test) {
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn(cliente.getEmail());

        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(auth);

        when(usuarioRepository.findByEmail(cliente.getEmail())).thenReturn(Optional.of(cliente));

        try (MockedStatic<SecurityContextHolder> mocked = mockStatic(SecurityContextHolder.class)) {
            mocked.when(SecurityContextHolder::getContext).thenReturn(securityContext);
            test.run();
        }
    }
}
