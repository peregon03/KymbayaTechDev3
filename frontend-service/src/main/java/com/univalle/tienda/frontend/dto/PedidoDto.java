package com.univalle.tienda.frontend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PedidoDto {
    public Long id;
    public Long clienteId;
    public String clienteNombre;
    public LocalDateTime fecha;
    public String estado;
    public BigDecimal total;
    public String observaciones;
    public int cantidadItems;
    public List<DetalleDto> detalles = new ArrayList<>();

    public String getBadgeClass() {
        if (estado == null) {
            return "text-bg-secondary";
        }
        return switch (estado) {
            case "PENDIENTE" -> "text-bg-warning";
            case "PAGADO" -> "text-bg-success";
            case "ENVIADO" -> "text-bg-primary";
            case "CANCELADO" -> "text-bg-secondary";
            default -> "text-bg-light";
        };
    }

    public boolean isCancelado() {
        return "CANCELADO".equals(estado);
    }
}
