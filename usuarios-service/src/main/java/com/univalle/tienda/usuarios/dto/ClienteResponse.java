package com.univalle.tienda.usuarios.dto;

import java.time.LocalDateTime;

public record ClienteResponse(
        Long id,
        String nombre,
        String apellido,
        String nombreCompleto,
        String documento,
        String email,
        String telefono,
        String direccion,
        Long usuarioId,
        String usuarioUsername,
        LocalDateTime createdAt) {
}
