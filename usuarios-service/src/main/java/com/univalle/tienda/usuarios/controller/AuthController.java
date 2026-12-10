package com.univalle.tienda.usuarios.controller;

import com.univalle.tienda.usuarios.dto.LoginRequest;
import com.univalle.tienda.usuarios.dto.LoginResponse;
import com.univalle.tienda.usuarios.dto.RegisterRequest;
import com.univalle.tienda.usuarios.dto.UsuarioResponse;
import com.univalle.tienda.usuarios.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.registrar(request);
    }
}
