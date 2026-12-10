package com.univalle.tienda.inventario.dto;

import com.univalle.tienda.inventario.entity.TipoMovimiento;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** ENTRADA y SALIDA requieren cantidad positiva; AJUSTE admite valores con signo (distintos de cero). */
public record MovimientoRequest(
        @NotNull(message = "El producto es obligatorio") Long productoId,
        @NotNull(message = "El tipo es obligatorio") TipoMovimiento tipo,
        @NotNull(message = "La cantidad es obligatoria") Integer cantidad,
        @Size(max = 150, message = "El motivo no puede superar 150 caracteres") String motivo) {
}
