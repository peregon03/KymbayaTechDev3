package com.univalle.tienda.usuarios.service;

import com.univalle.tienda.usuarios.dto.LoginRequest;
import com.univalle.tienda.usuarios.dto.LoginResponse;
import com.univalle.tienda.usuarios.dto.RegisterRequest;
import com.univalle.tienda.usuarios.dto.UsuarioResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    UsuarioResponse registrar(RegisterRequest request);
}
