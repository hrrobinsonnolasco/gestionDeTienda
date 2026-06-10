package com.Api.demo.repository;

import com.Api.demo.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByUsuario_IdOrderByFechaPedidoDesc(Long usuarioId);

    Optional<Pedido> findByIdAndUsuario_Id(Long id, Long usuarioId);
}