package com.univalle.tienda.pedidos.dto;

import java.math.BigDecimal;

public record DetalleResponse(
        Long id,
        Long productoId,
        String productoCodigo,
        String productoNombre,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal) {
}
