package com.univalle.tienda.usuarios.dto;

import java.time.LocalDateTime;

public record UsuarioResponse(Long id, String username, String rol, boolean activo, LocalDateTime createdAt) {
}
