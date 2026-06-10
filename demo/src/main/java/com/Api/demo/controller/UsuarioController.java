package com.Api.demo.controller;

import com.Api.demo.dto.UsuarioRequestDTO;
import com.Api.demo.dto.UsuarioResponseDTO;
import com.Api.demo.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuarios", description = "API para gestión de usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @Autowired
    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // GET - Obtener todos los usuarios
    @GetMapping
    @Operation(summary = "Obtener todos los usuarios", description = "Retorna una lista de todos los usuarios registrados")
    @ApiResponse(responseCode = "200", description = "Lista de usuarios obtenida exitosamente")
    public ResponseEntity<List<UsuarioResponseDTO>> getAllUsuarios() {
        List<UsuarioResponseDTO> usuarios = usuarioService.findAll();
        return ResponseEntity.ok(usuarios);
    }

    // GET - Obtener usuario por ID
    @GetMapping("/{id}")
    @Operation(summary = "Obtener usuario por ID", description = "Retorna un usuario específico por su ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<UsuarioResponseDTO> getUsuarioById(
            @Parameter(description = "ID del usuario a buscar", required = true)
            @PathVariable Long id) {
        UsuarioResponseDTO usuario = usuarioService.findById(id);
        return ResponseEntity.ok(usuario);
    }

    // GET - Obtener usuario por email
    @GetMapping("/email/{email}")
    @Operation(summary = "Obtener usuario por email", description = "Retorna un usuario específico por su email")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Usuario encontrado"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<UsuarioResponseDTO> getUsuarioByEmail(
            @Parameter(description = "Email del usuario a buscar", required = true)
            @PathVariable String email) {
        UsuarioResponseDTO usuario = usuarioService.findByEmail(email);
        return ResponseEntity.ok(usuario);
    }

    // GET - Buscar usuarios por nombre
    @GetMapping("/buscar")
    @Operation(summary = "Buscar usuarios por nombre", description = "Busca usuarios cuyo nombre contenga el texto especificado")
    @ApiResponse(responseCode = "200", description = "Lista de usuarios que coinciden con la búsqueda")
    public ResponseEntity<List<UsuarioResponseDTO>> searchByNombre(
            @Parameter(description = "Texto a buscar en el nombre", required = true)
            @RequestParam String nombre) {
        List<UsuarioResponseDTO> usuarios = usuarioService.findByNombreContaining(nombre);
        return ResponseEntity.ok(usuarios);
    }

    // GET - Obtener solo usuarios activos
    @GetMapping("/activos")
    @Operation(summary = "Obtener usuarios activos", description = "Retorna una lista de solo los usuarios activos")
    @ApiResponse(responseCode = "200", description = "Lista de usuarios activos obtenida exitosamente")
    public ResponseEntity<List<UsuarioResponseDTO>> getActiveUsuarios() {
        List<UsuarioResponseDTO> usuarios = usuarioService.findActiveUsers();
        return ResponseEntity.ok(usuarios);
    }

    // POST - Crear nuevo usuario
    @PostMapping
    @Operation(summary = "Crear nuevo usuario", description = "Crea un nuevo usuario en el sistema")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Usuario creado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos de usuario inválidos o email duplicado")
    })
    public ResponseEntity<UsuarioResponseDTO> createUsuario(
            @Parameter(description = "Datos del usuario a crear", required = true)
            @Valid @RequestBody UsuarioRequestDTO usuarioRequestDTO) {
        UsuarioResponseDTO nuevoUsuario = usuarioService.create(usuarioRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoUsuario);
    }

    // PUT - Actualizar usuario existente
    @PutMapping("/{id}")
    @Operation(summary = "Actualizar usuario", description = "Actualiza completamente los datos de un usuario existente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Usuario actualizado exitosamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos o email duplicado"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<UsuarioResponseDTO> updateUsuario(
            @Parameter(description = "ID del usuario a actualizar", required = true)
            @PathVariable Long id,
            @Parameter(description = "Nuevos datos del usuario", required = true)
            @Valid @RequestBody UsuarioRequestDTO usuarioRequestDTO) {
        UsuarioResponseDTO usuarioActualizado = usuarioService.update(id, usuarioRequestDTO);
        return ResponseEntity.ok(usuarioActualizado);
    }

    // PATCH - Desactivar usuario (soft delete)
    @PatchMapping("/{id}/desactivar")
    @Operation(summary = "Desactivar usuario", description = "Desactiva un usuario (soft delete)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Usuario desactivado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<Void> deactivateUsuario(
            @Parameter(description = "ID del usuario a desactivar", required = true)
            @PathVariable Long id) {
        usuarioService.deactivate(id);
        return ResponseEntity.noContent().build();
    }

    // PATCH - Activar usuario
    @PatchMapping("/{id}/activar")
    @Operation(summary = "Activar usuario", description = "Activa un usuario previamente desactivado")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Usuario activado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<Void> activateUsuario(
            @Parameter(description = "ID del usuario a activar", required = true)
            @PathVariable Long id) {
        usuarioService.activate(id);
        return ResponseEntity.noContent().build();
    }

    // DELETE - Eliminar usuario (hard delete)
    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar usuario", description = "Elimina permanentemente un usuario del sistema (hard delete)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Usuario eliminado exitosamente"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<Void> deleteUsuario(
            @Parameter(description = "ID del usuario a eliminar", required = true)
            @PathVariable Long id) {
        usuarioService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
