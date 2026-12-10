package com.univalle.tienda.inventario.service;

import com.univalle.tienda.inventario.dto.DescontarRequest;
import com.univalle.tienda.inventario.dto.MovimientoRequest;
import com.univalle.tienda.inventario.dto.MovimientoResponse;
import com.univalle.tienda.inventario.entity.MovimientoInventario;
import com.univalle.tienda.inventario.entity.Producto;
import com.univalle.tienda.inventario.entity.TipoMovimiento;

import java.util.List;

public interface InventarioService {

    List<MovimientoResponse> listarMovimientos(Long productoId);

    MovimientoResponse registrar(MovimientoRequest request);

    MovimientoResponse descontar(DescontarRequest request);

    void eliminarMovimiento(Long id);

    /** Aplica un movimiento sobre un producto ya cargado (uso interno de la capa de servicio). */
    MovimientoInventario aplicar(Producto producto, TipoMovimiento tipo, int cantidad, String motivo);
}
