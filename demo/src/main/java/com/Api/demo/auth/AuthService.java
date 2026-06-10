package com.Api.demo.auth;

import com.Api.demo.auth.dto.*;
import com.Api.demo.model.Usuario;
import com.Api.demo.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public RegisterResponse register(RegisterRequest request) {
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Ya existe un usuario con el email: " + request.getEmail());
        }

        Usuario u = new Usuario();
        u.setNombre(request.getNombre());
        u.setEmail(request.getEmail());
        u.setPassword(passwordEncoder.encode(request.getPassword()));
        u.setRol(Usuario.RolUsuario.CLIENTE);
        u.setActivo(true);

        Usuario saved = usuarioRepository.save(u);

        return new RegisterResponse(
                saved.getId(),
                saved.getNombre(),
                saved.getEmail(),
                saved.getRol().name()
        );
    }

    public AuthResponse login(LoginRequest request) {
        Usuario u = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Credenciales inválidas"));

        if (!Boolean.TRUE.equals(u.getActivo())) {
            throw new RuntimeException("Usuario inactivado");
        }

        if (!passwordEncoder.matches(request.getPassword(), u.getPassword())) {
            throw new RuntimeException("Credenciales inválidas");
        }

        String token = jwtService.generateToken(u.getEmail(), u.getRol().name());
        return new AuthResponse(token, u.getEmail(), u.getRol().name());
    }
}