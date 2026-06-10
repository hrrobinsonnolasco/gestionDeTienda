package com.Api.demo.repository;

import com.Api.demo.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByActivoTrue();
    List<Producto> findByCategoria_Id(Long categoriaId);
    boolean existsBySku(String sku);
    boolean existsBySkuAndIdNot(String sku, Long id);
    long countByCategoria_Id(Long categoriaId);
}