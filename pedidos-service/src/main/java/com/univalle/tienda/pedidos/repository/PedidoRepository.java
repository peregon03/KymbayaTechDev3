package com.univalle.tienda.pedidos.repository;

import com.univalle.tienda.pedidos.entity.EstadoPedido;
import com.univalle.tienda.pedidos.entity.Pedido;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    @EntityGraph(attributePaths = "detalles")
    @Query("""
            SELECT p FROM Pedido p
            WHERE (:estado IS NULL OR p.estado = :estado)
              AND (:clienteId IS NULL OR p.clienteId = :clienteId)
            ORDER BY p.fecha DESC, p.id DESC
            """)
    List<Pedido> filtrar(@Param("estado") EstadoPedido estado, @Param("clienteId") Long clienteId);

    @EntityGraph(attributePaths = "detalles")
    Optional<Pedido> findWithDetallesById(Long id);
}
