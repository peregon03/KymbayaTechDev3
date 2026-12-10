package com.univalle.tienda.frontend.dto;

import java.time.LocalDateTime;

public class UsuarioDto {
    public Long id;
    public String username;
    public String rol;
    public boolean activo;
    public LocalDateTime createdAt;
}
