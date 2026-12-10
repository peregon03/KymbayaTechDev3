package com.univalle.tienda.pedidos.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/** Datos del producto devueltos por inventario-service (solo los campos que se necesitan). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductoRemoto(Long id, String codigo, String nombre, BigDecimal precio, Integer stock, boolean activo) {
}
