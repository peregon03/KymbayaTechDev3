package com.univalle.tienda.inventario.dto;

import java.time.LocalDateTime;

/** Formato uniforme de error: {timestamp, status, error, message, path}. */
public record ApiError(LocalDateTime timestamp, int status, String error, String message, String path) {
}
