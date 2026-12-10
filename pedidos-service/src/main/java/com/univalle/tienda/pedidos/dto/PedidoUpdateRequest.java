package com.univalle.tienda.pedidos.dto;

import com.univalle.tienda.pedidos.entity.EstadoPedido;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** PUT /api/pedidos/{id}: actualiza estado y observaciones (los items no se modifican). */
public record PedidoUpdateRequest(
        @NotNull(message = "El estado es obligatorio") EstadoPedido estado,
        @Size(max = 255, message = "Las observaciones no pueden superar 255 caracteres") String observaciones) {
}
