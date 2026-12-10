package com.univalle.tienda.frontend.service;

import com.univalle.tienda.frontend.client.ApiClient;
import com.univalle.tienda.frontend.dto.UsuarioDto;
import com.univalle.tienda.frontend.form.UsuarioForm;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {

    private static final ParameterizedTypeReference<List<UsuarioDto>> LISTA = new ParameterizedTypeReference<>() { };

    private final ApiClient api;

    public UsuarioService(ApiClient api) {
        this.api = api;
    }

    public List<UsuarioDto> listar() {
        return api.get("/api/usuarios", LISTA);
    }

    public UsuarioDto obtener(Long id) {
        return api.get("/api/usuarios/{id}", UsuarioDto.class, id);
    }

    public UsuarioDto guardar(UsuarioForm form) {
        if (form.getId() == null) {
            return api.post("/api/usuarios", form, UsuarioDto.class);
        }
        return api.put("/api/usuarios/{id}", form, UsuarioDto.class, form.getId());
    }

    public void eliminar(Long id) {
        api.delete("/api/usuarios/{id}", id);
    }
}
