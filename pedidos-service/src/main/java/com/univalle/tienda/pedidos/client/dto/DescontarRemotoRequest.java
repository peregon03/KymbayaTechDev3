package com.univalle.tienda.pedidos.client.dto;

/** Cuerpo para POST /api/inventario/descontar. */
public record DescontarRemotoRequest(Long productoId, Integer cantidad, String motivo) {
}
