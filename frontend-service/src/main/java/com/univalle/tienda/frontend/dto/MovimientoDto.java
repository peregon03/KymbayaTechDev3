package com.univalle.tienda.frontend.dto;

import java.time.LocalDateTime;

public class MovimientoDto {
    public Long id;
    public Long productoId;
    public String productoCodigo;
    public String productoNombre;
    public String tipo;
    public Integer cantidad;
    public String motivo;
    public LocalDateTime fecha;
    public Integer stockActual;

    public String getBadgeClass() {
        if (tipo == null) {
            return "text-bg-secondary";
        }
        return switch (tipo) {
            case "ENTRADA" -> "text-bg-success";
            case "SALIDA" -> "text-bg-danger";
            default -> "text-bg-info";
        };
    }
}
