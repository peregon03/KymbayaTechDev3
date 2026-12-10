package com.univalle.tienda.pedidos.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Datos del cliente devueltos por usuarios-service (solo los campos que se necesitan). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ClienteRemoto(Long id, String nombreCompleto, String documento, String email) {
}
