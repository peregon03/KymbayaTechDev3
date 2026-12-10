package com.univalle.tienda.frontend.service;

import com.univalle.tienda.frontend.client.ApiClient;
import com.univalle.tienda.frontend.client.ApiException;
import com.univalle.tienda.frontend.dto.PedidoDto;
import com.univalle.tienda.frontend.form.PedidoEdicionForm;
import com.univalle.tienda.frontend.form.PedidoForm;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class PedidoService {

    private static final ParameterizedTypeReference<List<PedidoDto>> LISTA = new ParameterizedTypeReference<>() { };

    private final ApiClient api;

    public PedidoService(ApiClient api) {
        this.api = api;
    }

    public List<PedidoDto> listar(String estado) {
        if (estado == null || estado.isBlank()) {
            return api.get("/api/pedidos", LISTA);
        }
        return api.get("/api/pedidos?estado={e}", LISTA, estado);
    }

    public PedidoDto obtener(Long id) {
        return api.get("/api/pedidos/{id}", PedidoDto.class, id);
    }

    /** Convierte las lineas del formulario en {clienteId, observaciones, items:[{productoId, cantidad}]}. */
    public PedidoDto crear(PedidoForm form) {
        List<Map<String, Object>> items = new ArrayList<>();
        for (int i = 0; i < form.getProductoId().size(); i++) {
            Long productoId = form.getProductoId().get(i);
            Integer cantidad = i < form.getCantidad().size() ? form.getCantidad().get(i) : null;
            if (productoId != null) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("productoId", productoId);
                item.put("cantidad", cantidad);
                items.add(item);
            }
        }
        if (form.getClienteId() == null) {
            throw new ApiException(400, "Seleccione un cliente");
        }
        if (items.isEmpty()) {
            throw new ApiException(400, "Agregue al menos un producto al pedido");
        }
        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("clienteId", form.getClienteId());
        cuerpo.put("observaciones", form.getObservaciones());
        cuerpo.put("items", items);
        return api.post("/api/pedidos", cuerpo, PedidoDto.class);
    }

    /** PUT: estado + observaciones. */
    public PedidoDto actualizar(Long id, PedidoEdicionForm form) {
        return api.put("/api/pedidos/{id}", form, PedidoDto.class, id);
    }

    /** PATCH: solo estado. */
    public PedidoDto cambiarEstado(Long id, String estado) {
        return api.patch("/api/pedidos/{id}/estado", Map.of("estado", estado), PedidoDto.class, id);
    }

    public void eliminar(Long id) {
        api.delete("/api/pedidos/{id}", id);
    }
}
