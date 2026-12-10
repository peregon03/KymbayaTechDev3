package com.univalle.tienda.inventario.dto;

import java.time.LocalDateTime;

public record MovimientoResponse(
        Long id,
        Long productoId,
        String productoCodigo,
        String productoNombre,
        String tipo,
        Integer cantidad,
        String motivo,
        LocalDateTime fecha,
        Integer stockActual) {
}
