package com.univalle.tienda.frontend.service;

import com.univalle.tienda.frontend.client.ApiClient;
import com.univalle.tienda.frontend.dto.MovimientoDto;
import com.univalle.tienda.frontend.form.MovimientoForm;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InventarioService {

    private static final ParameterizedTypeReference<List<MovimientoDto>> LISTA = new ParameterizedTypeReference<>() { };

    private final ApiClient api;

    public InventarioService(ApiClient api) {
        this.api = api;
    }

    public List<MovimientoDto> movimientos(Long productoId) {
        if (productoId == null) {
            return api.get("/api/inventario/movimientos", LISTA);
        }
        return api.get("/api/productos/{id}/movimientos", LISTA, productoId);
    }

    public MovimientoDto registrar(MovimientoForm form) {
        return api.post("/api/inventario/movimientos", form, MovimientoDto.class);
    }

    public void eliminar(Long id) {
        api.delete("/api/inventario/movimientos/{id}", id);
    }
}
