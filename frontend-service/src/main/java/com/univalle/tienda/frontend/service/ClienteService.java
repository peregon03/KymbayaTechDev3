package com.univalle.tienda.frontend.service;

import com.univalle.tienda.frontend.client.ApiClient;
import com.univalle.tienda.frontend.dto.ClienteDto;
import com.univalle.tienda.frontend.form.ClienteForm;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClienteService {

    private static final ParameterizedTypeReference<List<ClienteDto>> LISTA = new ParameterizedTypeReference<>() { };

    private final ApiClient api;

    public ClienteService(ApiClient api) {
        this.api = api;
    }

    public List<ClienteDto> listar(String q) {
        if (q == null || q.isBlank()) {
            return api.get("/api/clientes", LISTA);
        }
        return api.get("/api/clientes/buscar?q={q}", LISTA, q.trim());
    }

    public ClienteDto obtener(Long id) {
        return api.get("/api/clientes/{id}", ClienteDto.class, id);
    }

    public ClienteDto guardar(ClienteForm form) {
        if (form.getId() == null) {
            return api.post("/api/clientes", form, ClienteDto.class);
        }
        return api.put("/api/clientes/{id}", form, ClienteDto.class, form.getId());
    }

    public void eliminar(Long id) {
        api.delete("/api/clientes/{id}", id);
    }
}
