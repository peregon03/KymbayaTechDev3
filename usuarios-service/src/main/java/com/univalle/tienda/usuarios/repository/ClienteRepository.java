package com.univalle.tienda.usuarios.repository;

import com.univalle.tienda.usuarios.entity.Cliente;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    @EntityGraph(attributePaths = "usuario")
    List<Cliente> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = "usuario")
    @Query("""
            SELECT c FROM Cliente c
            WHERE LOWER(CONCAT(c.nombre, ' ', c.apellido)) LIKE LOWER(CONCAT('%', :q, '%'))
               OR c.documento LIKE CONCAT('%', :q, '%')
               OR LOWER(c.email) LIKE LOWER(CONCAT('%', :q, '%'))
            ORDER BY c.id
            """)
    List<Cliente> buscar(@Param("q") String q);

    boolean existsByDocumento(String documento);

    boolean existsByDocumentoAndIdNot(String documento, Long id);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);
}
