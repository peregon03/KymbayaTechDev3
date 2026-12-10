package com.univalle.tienda.frontend.service;

import com.univalle.tienda.frontend.client.ApiClient;
import com.univalle.tienda.frontend.dto.ProductoDto;
import com.univalle.tienda.frontend.form.ProductoForm;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductoService {

    private static final ParameterizedTypeReference<List<ProductoDto>> LISTA = new ParameterizedTypeReference<>() { };
    private static final ParameterizedTypeReference<List<String>> TEXTOS = new ParameterizedTypeReference<>() { };

    private final ApiClient api;

    public ProductoService(ApiClient api) {
        this.api = api;
    }

    public List<ProductoDto> listar(String categoria, String nombre) {
        return api.get("/api/productos?categoria={c}&nombre={n}", LISTA,
                categoria == null ? "" : categoria, nombre == null ? "" : nombre.trim());
    }

    public List<ProductoDto> listarTodos() {
        return api.get("/api/productos", LISTA);
    }

    public List<String> categorias() {
        return api.get("/api/productos/categorias", TEXTOS);
    }

    public ProductoDto obtener(Long id) {
        return api.get("/api/productos/{id}", ProductoDto.class, id);
    }

    public ProductoDto guardar(ProductoForm form) {
        if (form.getId() == null) {
            return api.post("/api/productos", form, ProductoDto.class);
        }
        return api.put("/api/productos/{id}", form, ProductoDto.class, form.getId());
    }

    public void eliminar(Long id) {
        api.delete("/api/productos/{id}", id);
    }
}
