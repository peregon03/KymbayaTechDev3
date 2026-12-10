package com.univalle.tienda.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClienteRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 80, message = "El nombre no puede superar 80 caracteres")
        String nombre,
        @NotBlank(message = "El apellido es obligatorio")
        @Size(max = 80, message = "El apellido no puede superar 80 caracteres")
        String apellido,
        @NotBlank(message = "El documento es obligatorio")
        @Pattern(regexp = "\\d{5,20}", message = "El documento debe tener entre 5 y 20 digitos")
        String documento,
        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no es valido")
        @Size(max = 120, message = "El email no puede superar 120 caracteres")
        String email,
        @Pattern(regexp = "^$|[0-9+ ()-]{7,20}", message = "El telefono no es valido")
        String telefono,
        @Size(max = 150, message = "La direccion no puede superar 150 caracteres")
        String direccion,
        Long usuarioId) {
}
