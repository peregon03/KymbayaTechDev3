package com.univalle.tienda.pedidos.client.dto;

/** Cuerpo para POST /api/inventario/movimientos. */
public record MovimientoRemotoRequest(Long productoId, String tipo, Integer cantidad, String motivo) {
}
