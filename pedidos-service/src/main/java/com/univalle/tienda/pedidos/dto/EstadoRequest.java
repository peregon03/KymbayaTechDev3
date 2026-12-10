package com.univalle.tienda.pedidos.dto;

import com.univalle.tienda.pedidos.entity.EstadoPedido;
import jakarta.validation.constraints.NotNull;

/** PATCH /api/pedidos/{id}/estado */
public record EstadoRequest(@NotNull(message = "El estado es obligatorio") EstadoPedido estado) {
}
