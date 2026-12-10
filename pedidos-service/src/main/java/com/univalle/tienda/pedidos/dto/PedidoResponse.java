package com.univalle.tienda.pedidos.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(
        Long id,
        Long clienteId,
        String clienteNombre,
        LocalDateTime fecha,
        String estado,
        BigDecimal total,
        String observaciones,
        int cantidadItems,
        List<DetalleResponse> detalles) {
}
