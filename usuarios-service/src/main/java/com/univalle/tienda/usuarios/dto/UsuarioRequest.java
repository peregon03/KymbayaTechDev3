package com.univalle.tienda.usuarios.dto;

import com.univalle.tienda.usuarios.entity.Rol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Crear / actualizar usuario. La contraseña es obligatoria al crear;
 * al actualizar, si llega vacia se conserva la actual.
 */
public record UsuarioRequest(
        @NotBlank(message = "El usuario es obligatorio")
        @Size(min = 3, max = 50, message = "El usuario debe tener entre 3 y 50 caracteres")
        String username,
        @Size(max = 72, message = "La contraseña no puede superar 72 caracteres")
        String password,
        @NotNull(message = "El rol es obligatorio")
        Rol rol,
        Boolean activo) {
}
