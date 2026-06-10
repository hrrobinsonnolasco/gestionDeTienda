package com.Api.demo.service;

import com.Api.demo.dto.UsuarioRequestDTO;
import com.Api.demo.dto.UsuarioResponseDTO;
import com.Api.demo.exception.ResourceNotFoundException;
import com.Api.demo.model.Usuario;
import com.Api.demo.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class UsuarioService {

    private static final Logger logger = LoggerFactory.getLogger(UsuarioService.class);
    private final UsuarioRepository usuarioRepository;

    @Autowired
    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    // Obtener todos los usuarios
    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> findAll() {
        return usuarioRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    // Obtener usuario por ID
    @Transactional(readOnly = true)
    public UsuarioResponseDTO findById(Long id) {
        logger.info("Buscando usuario con ID: {}", id);
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));
        logger.info("Usuario encontrado: {}", usuario.getEmail());
        return toResponseDTO(usuario);
    }

    // Obtener usuario por email
    @Transactional(readOnly = true)
    public UsuarioResponseDTO findByEmail(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "email", email));
        return toResponseDTO(usuario);
    }

    // Buscar usuarios por nombre (búsqueda parcial)
    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> findByNombreContaining(String nombre) {
        return usuarioRepository.findByNombreContainingIgnoreCase(nombre)
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    // Obtener solo usuarios activos
    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> findActiveUsers() {
        return usuarioRepository.findByActivoTrue()
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    // Crear nuevo usuario
    public UsuarioResponseDTO create(UsuarioRequestDTO usuarioRequestDTO) {
        logger.info("Creando nuevo usuario con email: {}", usuarioRequestDTO.getEmail());
        
        // Verificar si el email ya existe
        if (usuarioRepository.existsByEmail(usuarioRequestDTO.getEmail())) {
            logger.error("Email ya existe: {}", usuarioRequestDTO.getEmail());
            throw new RuntimeException("Ya existe un usuario con el email: " + usuarioRequestDTO.getEmail());
        }

        Usuario usuario = toEntity(usuarioRequestDTO);
        // Si no se especifica activo, por defecto es true
        if (usuario.getActivo() == null) {
            usuario.setActivo(true);
        }
        
        Usuario usuarioGuardado = usuarioRepository.save(usuario);
        logger.info("Usuario creado exitosamente con ID: {}", usuarioGuardado.getId());
        return toResponseDTO(usuarioGuardado);
    }

    // Actualizar usuario existente
    public UsuarioResponseDTO update(Long id, UsuarioRequestDTO usuarioRequestDTO) {
        logger.info("Actualizando usuario con ID: {}", id);
        Usuario usuarioExistente = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));

        // Verificar si el nuevo email ya está en uso por otro usuario
        if (!usuarioExistente.getEmail().equals(usuarioRequestDTO.getEmail()) &&
            usuarioRepository.existsByEmail(usuarioRequestDTO.getEmail())) {
            logger.error("Email ya existe: {}", usuarioRequestDTO.getEmail());
            throw new RuntimeException("Ya existe un usuario con el email: " + usuarioRequestDTO.getEmail());
        }

        // Actualizar campos
        usuarioExistente.setNombre(usuarioRequestDTO.getNombre());
        usuarioExistente.setEmail(usuarioRequestDTO.getEmail());
        usuarioExistente.setTelefono(usuarioRequestDTO.getTelefono());
        usuarioExistente.setDireccion(usuarioRequestDTO.getDireccion());
        if (usuarioRequestDTO.getActivo() != null) {
            usuarioExistente.setActivo(usuarioRequestDTO.getActivo());
        }

        Usuario usuarioActualizado = usuarioRepository.save(usuarioExistente);
        logger.info("Usuario actualizado exitosamente con ID: {}", usuarioActualizado.getId());
        return toResponseDTO(usuarioActualizado);
    }

    // Desactivar usuario (soft delete)
    public void deactivate(Long id) {
        logger.info("Desactivando usuario con ID: {}", id);
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));
        usuario.setActivo(false);
        usuarioRepository.save(usuario);
        logger.info("Usuario desactivado exitosamente con ID: {}", id);
    }

    // Activar usuario
    public void activate(Long id) {
        logger.info("Activando usuario con ID: {}", id);
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));
        usuario.setActivo(true);
        usuarioRepository.save(usuario);
        logger.info("Usuario activado exitosamente con ID: {}", id);
    }

    // Eliminar usuario (hard delete)
    public void delete(Long id) {
        logger.info("Eliminando usuario con ID: {}", id);
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", "id", id));
        usuarioRepository.delete(usuario);
        logger.info("Usuario eliminado exitosamente con ID: {}", id);
    }

    // Mapeo de Entity a DTO
    private UsuarioResponseDTO toResponseDTO(Usuario usuario) {
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getTelefono(),
                usuario.getDireccion(),
                usuario.getActivo(),
                usuario.getFechaCreacion(),
                usuario.getFechaActualizacion()
        );
    }

    // Mapeo de DTO a Entity
    private Usuario toEntity(UsuarioRequestDTO usuarioRequestDTO) {
        Usuario usuario = new Usuario();
        usuario.setNombre(usuarioRequestDTO.getNombre());
        usuario.setEmail(usuarioRequestDTO.getEmail());
        usuario.setTelefono(usuarioRequestDTO.getTelefono());
        usuario.setDireccion(usuarioRequestDTO.getDireccion());
        usuario.setActivo(usuarioRequestDTO.getActivo());
        return usuario;
    }
}
