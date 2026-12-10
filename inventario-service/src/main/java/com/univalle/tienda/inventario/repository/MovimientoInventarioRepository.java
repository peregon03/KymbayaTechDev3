package com.univalle.tienda.inventario.repository;

import com.univalle.tienda.inventario.entity.MovimientoInventario;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Long> {

    @EntityGraph(attributePaths = "producto")
    List<MovimientoInventario> findAllByOrderByFechaDescIdDesc();

    @EntityGraph(attributePaths = "producto")
    List<MovimientoInventario> findByProductoIdOrderByFechaDescIdDesc(Long productoId);
}
