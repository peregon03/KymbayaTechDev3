package com.univalle.tienda.inventario.mapper;

import com.univalle.tienda.inventario.dto.MovimientoResponse;
import com.univalle.tienda.inventario.entity.MovimientoInventario;
import com.univalle.tienda.inventario.entity.Producto;
import org.springframework.stereotype.Component;

@Component
public class MovimientoMapper {

    public MovimientoResponse toResponse(MovimientoInventario m) {
        Producto p = m.getProducto();
        return new MovimientoResponse(m.getId(), p.getId(), p.getCodigo(), p.getNombre(), m.getTipo().name(),
                m.getCantidad(), m.getMotivo(), m.getFecha(), p.getStock());
    }
}
