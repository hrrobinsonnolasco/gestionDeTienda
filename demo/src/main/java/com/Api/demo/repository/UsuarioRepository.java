package com.Api.demo.repository;

import com.Api.demo.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Buscar por email
    Optional<Usuario> findByEmail(String email);

    // Verificar si existe email
    boolean existsByEmail(String email);

    // Buscar usuarios activos
    List<Usuario> findByActivoTrue();

    // Buscar por nombre (búsqueda parcial, case-insensitive)
    List<Usuario> findByNombreContainingIgnoreCase(String nombre);

    // Query personalizada: buscar usuarios con email que contenga un dominio específico
    @Query("SELECT u FROM Usuario u WHERE u.email LIKE %:domain")
    List<Usuario> findByEmailDomain(@Param("domain") String domain);

    // Query personalizada: contar usuarios activos
    @Query("SELECT COUNT(u) FROM Usuario u WHERE u.activo = true")
    long countActiveUsers();
}
