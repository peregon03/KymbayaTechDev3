package com.univalle.tienda.frontend.service;

import com.univalle.tienda.frontend.client.ApiClient;
import com.univalle.tienda.frontend.dto.LoginResponseDto;
import com.univalle.tienda.frontend.form.LoginForm;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final ApiClient api;

    public AuthService(ApiClient api) {
        this.api = api;
    }

    public LoginResponseDto login(LoginForm form) {
        return api.post("/api/auth/login", form, LoginResponseDto.class);
    }
}
