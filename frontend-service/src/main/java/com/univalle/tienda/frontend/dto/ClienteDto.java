package com.univalle.tienda.frontend.dto;

import java.time.LocalDateTime;

/** Vista de un cliente recibido del gateway (campos publicos para usarlos directo en Thymeleaf). */
public class ClienteDto {
    public Long id;
    public String nombre;
    public String apellido;
    public String nombreCompleto;
    public String documento;
    public String email;
    public String telefono;
    public String direccion;
    public Long usuarioId;
    public String usuarioUsername;
    public LocalDateTime createdAt;
}
