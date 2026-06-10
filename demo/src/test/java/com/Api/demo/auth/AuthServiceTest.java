package com.Api.demo.auth;

import com.Api.demo.auth.dto.AuthResponse;
import com.Api.demo.auth.dto.LoginRequest;
import com.Api.demo.auth.dto.RegisterRequest;
import com.Api.demo.model.Usuario;
import com.Api.demo.repository.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias de AuthService (login y register).
 * No usa HTTP ni base de datos real: los repos son mocks.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    @DisplayName("login con credenciales válidas devuelve token y rol")
    void login_credencialesValidas_devuelveToken() {
        Usuario usuario = new Usuario();
        usuario.setEmail("cliente@test.com");
        usuario.setPassword("hash");
        usuario.setRol(Usuario.RolUsuario.CLIENTE);
        usuario.setActivo(true);

        when(usuarioRepository.findByEmail("cliente@test.com")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("secret123", "hash")).thenReturn(true);
        when(jwtService.generateToken("cliente@test.com", "CLIENTE")).thenReturn("jwt-fake");

        LoginRequest request = new LoginRequest();
        request.setEmail("cliente@test.com");
        request.setPassword("secret123");

        AuthResponse response = authService.login(request);

        assertEquals("jwt-fake", response.getToken());
        assertEquals("cliente@test.com", response.getEmail());
        assertEquals("CLIENTE", response.getRol());
    }

    @Test
    @DisplayName("login con password incorrecta lanza excepción")
    void login_passwordIncorrecta_lanzaExcepcion() {
        Usuario usuario = new Usuario();
        usuario.setEmail("cliente@test.com");
        usuario.setPassword("hash");
        usuario.setActivo(true);

        when(usuarioRepository.findByEmail("cliente@test.com")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        LoginRequest request = new LoginRequest();
        request.setEmail("cliente@test.com");
        request.setPassword("mala");

        RuntimeException ex = assertThrows(RuntimeException.class, () -> authService.login(request));
        assertEquals("Credenciales inválidas", ex.getMessage());
        verify(jwtService, never()).generateToken(anyString(), anyString());
    }

    @Test
    @DisplayName("register con email duplicado lanza excepción")
    void register_emailDuplicado_lanzaExcepcion() {
        when(usuarioRepository.existsByEmail("nuevo@test.com")).thenReturn(true);

        RegisterRequest request = new RegisterRequest();
        request.setNombre("Nuevo");
        request.setEmail("nuevo@test.com");
        request.setPassword("secret123");

        RuntimeException ex = assertThrows(RuntimeException.class, () -> authService.register(request));
        assertTrue(ex.getMessage().contains("nuevo@test.com"));
        verify(usuarioRepository, never()).save(any());
    }
}
