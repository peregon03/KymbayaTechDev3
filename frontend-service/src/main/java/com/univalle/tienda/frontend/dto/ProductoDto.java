package com.univalle.tienda.frontend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ProductoDto {
    public Long id;
    public String codigo;
    public String nombre;
    public String descripcion;
    public String categoria;
    public BigDecimal precio;
    public Integer stock;
    public boolean activo;
    public boolean stockBajo;
    public LocalDateTime createdAt;
}
