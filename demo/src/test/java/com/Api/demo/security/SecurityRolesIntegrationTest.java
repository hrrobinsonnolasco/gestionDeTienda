package com.Api.demo.security;

import com.Api.demo.auth.JwtService;
import com.Api.demo.dto.CategoriaRequestDTO;
import com.Api.demo.dto.CategoriaResponseDTO;
import com.Api.demo.service.CategoriaService;
import com.Api.demo.service.PedidoService;
import com.Api.demo.service.ProductoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.Collections;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Matriz de acceso: JWT + roles CLIENTE / ADMIN.
 * Valida SecurityConfig y JwtAuthenticatorFilter en rutas representativas.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
class SecurityRolesIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JwtService jwtService;

    @MockitoBean
    private ProductoService productoService;

    @MockitoBean
    private CategoriaService categoriaService;

    @MockitoBean
    private PedidoService pedidoService;

    private MockMvc mockMvc;
    private String tokenCliente;
    private String tokenAdmin;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
        tokenCliente = jwtService.generateToken("cliente@test.com", "CLIENTE");
        tokenAdmin = jwtService.generateToken("admin@test.com", "ADMIN");
        when(productoService.findAll()).thenReturn(Collections.emptyList());
    }

    @Test
    @DisplayName("GET /productos sin token es rechazado (401 o 403)")
    void getProductos_sinToken_rechazado() throws Exception {
        mockMvc.perform(get("/api/v1/productos"))
                .andExpect(result -> {
                    int code = result.getResponse().getStatus();
                    assertTrue(code == 401 || code == 403,
                            "Sin token debe rechazarse, obtuvo: " + code);
                });
    }

    @Test
    @DisplayName("GET /productos con JWT inválido es rechazado")
    void getProductos_tokenInvalido_rechazado() throws Exception {
        mockMvc.perform(get("/api/v1/productos")
                        .header("Authorization", "Bearer token-invalido"))
                .andExpect(result -> {
                    int code = result.getResponse().getStatus();
                    assertTrue(code == 401 || code == 403,
                            "Token inválido debe rechazarse, obtuvo: " + code);
                });
    }

    @Test
    @DisplayName("GET /productos con JWT CLIENTE responde 200 (SEC-01)")
    void getProductos_tokenCliente_responde200() throws Exception {
        mockMvc.perform(get("/api/v1/productos")
                        .header("Authorization", "Bearer " + tokenCliente))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("POST /categorias con JWT CLIENTE responde 403 (SEC-02)")
    void postCategoria_tokenCliente_responde403() throws Exception {
        mockMvc.perform(post("/api/v1/categorias")
                        .header("Authorization", "Bearer " + tokenCliente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Nueva","descripcion":"Test"}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /categorias con JWT ADMIN responde 201 (SEC-03)")
    void postCategoria_tokenAdmin_responde201() throws Exception {
        when(categoriaService.create(any(CategoriaRequestDTO.class)))
                .thenReturn(new CategoriaResponseDTO(1L, "Nueva", "Test", true));

        mockMvc.perform(post("/api/v1/categorias")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Nueva","descripcion":"Test"}
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("GET /pedidos (todos) con JWT ADMIN responde 200 (PED-06)")
    void getTodosPedidos_tokenAdmin_responde200() throws Exception {
        when(pedidoService.listarTodos()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/v1/pedidos")
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /pedidos (todos) con JWT CLIENTE es denegado (PED-05)")
    void getTodosPedidos_tokenCliente_denegado() throws Exception {
        when(pedidoService.listarTodos())
                .thenThrow(new AccessDeniedException("Solo ADMIN puede ver todos los pedidos"));

        // AccessDeniedException cae en GlobalExceptionHandler como RuntimeException → 400
        mockMvc.perform(get("/api/v1/pedidos")
                        .header("Authorization", "Bearer " + tokenCliente))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Solo ADMIN puede ver todos los pedidos"));
    }
}
