package com.univalle.tienda.inventario.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Usado por pedidos-service para descontar stock al crear un pedido. */
public record DescontarRequest(
        @NotNull(message = "El producto es obligatorio") Long productoId,
        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad debe ser mayor que cero") Integer cantidad,
        @Size(max = 150, message = "El motivo no puede superar 150 caracteres") String motivo) {
}
