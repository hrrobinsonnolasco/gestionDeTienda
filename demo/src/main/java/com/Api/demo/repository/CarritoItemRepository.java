package com.Api.demo.repository;

import com.Api.demo.model.CarritoItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CarritoItemRepository extends JpaRepository<CarritoItem, Long> {

    List<CarritoItem> findByUsuario_IdOrderByIdAsc(Long usuarioId);

    Optional<CarritoItem> findByUsuario_IdAndProducto_Id(Long usuarioId, Long productoId);

    Optional<CarritoItem> findByIdAndUsuario_Id(Long id, Long usuarioId);

    void deleteByUsuario_Id(Long usuarioId);
}