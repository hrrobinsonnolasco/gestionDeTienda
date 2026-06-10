package com.Api.demo.controller;

import com.Api.demo.auth.JwtService;
import com.Api.demo.dto.PedidoResponseDTO;
import com.Api.demo.service.PedidoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * PASO 3 — Integración HTTP con MockMvc.
 *
 * MockMvc simula peticiones HTTP sin navegador ni Postman.
 * Usamos Spring completo (misma seguridad que producción) y mockeamos solo PedidoService.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
class PedidoControllerIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private PedidoService pedidoService;

    private MockMvc mockMvc;
    private String tokenCliente;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
        tokenCliente = jwtService.generateToken("cliente@test.com", "CLIENTE");
    }

    @Test
    @DisplayName("POST /pedidos sin token responde 401 o 403")
    void crearPedido_sinToken_rechazaAcceso() throws Exception {
        mockMvc.perform(post("/api/v1/pedidos")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(result -> {
                    int code = result.getResponse().getStatus();
                    assertTrue(code == 401 || code == 403,
                            "Sin token debe rechazarse (401 o 403), obtuvo: " + code);
                });
    }

    @Test
    @DisplayName("POST /pedidos con carrito vacío responde 400 (PED-02)")
    void crearPedido_carritoVacio_retorna400() throws Exception {
        when(pedidoService.crearDesdeCarrito())
                .thenThrow(new IllegalArgumentException("El carrito está vacío"));

        mockMvc.perform(post("/api/v1/pedidos")
                        .header("Authorization", "Bearer " + tokenCliente)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El carrito está vacío"))
                .andExpect(jsonPath("$.path").value("/api/v1/pedidos"));
    }

    @Test
    @DisplayName("POST /pedidos con JWT válido responde 201 (PED-01)")
    void crearPedido_conToken_retorna201() throws Exception {
        PedidoResponseDTO respuesta = new PedidoResponseDTO();
        respuesta.setId(1L);
        respuesta.setUsuarioId(10L);
        respuesta.setUsuarioEmail("cliente@test.com");
        respuesta.setTotal(new BigDecimal("100.00"));
        respuesta.setEstado("CONFIRMADO");
        respuesta.setDireccionEnvio("Calle Falsa 123");
        respuesta.setItems(Collections.emptyList());

        when(pedidoService.crearDesdeCarrito()).thenReturn(respuesta);

        mockMvc.perform(post("/api/v1/pedidos")
                        .header("Authorization", "Bearer " + tokenCliente)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.total").value(100.00))
                .andExpect(jsonPath("$.estado").value("CONFIRMADO"));
    }
}
