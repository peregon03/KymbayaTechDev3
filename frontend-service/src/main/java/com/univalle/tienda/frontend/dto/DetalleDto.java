package com.univalle.tienda.frontend.dto;

import java.math.BigDecimal;

public class DetalleDto {
    public Long id;
    public Long productoId;
    public String productoCodigo;
    public String productoNombre;
    public Integer cantidad;
    public BigDecimal precioUnitario;
    public BigDecimal subtotal;
}
