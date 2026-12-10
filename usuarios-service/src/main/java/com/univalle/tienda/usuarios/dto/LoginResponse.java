package com.univalle.tienda.usuarios.dto;

public record LoginResponse(String token, String username, String rol) {
}
