package com.univalle.tienda.inventario.mapper;

import com.univalle.tienda.inventario.dto.ProductoRequest;
import com.univalle.tienda.inventario.dto.ProductoResponse;
import com.univalle.tienda.inventario.entity.Producto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ProductoMapper {

    private final int umbralStockBajo;

    public ProductoMapper(@Value("${inventario.umbral-stock-bajo:5}") int umbralStockBajo) {
        this.umbralStockBajo = umbralStockBajo;
    }

    public ProductoResponse toResponse(Producto p) {
        return new ProductoResponse(p.getId(), p.getCodigo(), p.getNombre(), p.getDescripcion(), p.getCategoria(),
                p.getPrecio(), p.getStock(), p.isActivo(), p.getStock() < umbralStockBajo, p.getCreatedAt());
    }

    /** Copia los datos descriptivos; el stock se gestiona en el servicio mediante movimientos. */
    public void copiar(ProductoRequest req, Producto p) {
        p.setCodigo(req.codigo().trim().toUpperCase());
        p.setNombre(req.nombre().trim());
        p.setDescripcion(req.descripcion() == null || req.descripcion().isBlank() ? null : req.descripcion().trim());
        p.setCategoria(req.categoria().trim());
        p.setPrecio(req.precio());
        p.setActivo(req.activo() == null || req.activo());
    }
}
