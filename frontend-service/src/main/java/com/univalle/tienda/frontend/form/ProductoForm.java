package com.univalle.tienda.frontend.form;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.univalle.tienda.frontend.dto.ProductoDto;

import java.math.BigDecimal;

public class ProductoForm {
    private Long id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private String categoria;
    private BigDecimal precio;
    private Integer stock = 0;
    private boolean activo = true;

    public static ProductoForm desde(ProductoDto p) {
        ProductoForm f = new ProductoForm();
        f.id = p.id;
        f.codigo = p.codigo;
        f.nombre = p.nombre;
        f.descripcion = p.descripcion;
        f.categoria = p.categoria;
        f.precio = p.precio;
        f.stock = p.stock;
        f.activo = p.activo;
        return f;
    }

    @JsonIgnore
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
