package com.univalle.tienda.pedidos.controller;

import com.univalle.tienda.pedidos.dto.EstadoRequest;
import com.univalle.tienda.pedidos.dto.PedidoRequest;
import com.univalle.tienda.pedidos.dto.PedidoResponse;
import com.univalle.tienda.pedidos.dto.PedidoUpdateRequest;
import com.univalle.tienda.pedidos.entity.EstadoPedido;
import com.univalle.tienda.pedidos.service.PedidoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService service;

    public PedidoController(PedidoService service) {
        this.service = service;
    }

    @GetMapping
    public List<PedidoResponse> listar(@RequestParam(required = false) EstadoPedido estado,
                                       @RequestParam(required = false) Long clienteId) {
        return service.listar(estado, clienteId);
    }

    @GetMapping("/{id}")
    public PedidoResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponse crear(@Valid @RequestBody PedidoRequest request) {
        return service.crear(request);
    }

    @PutMapping("/{id}")
    public PedidoResponse actualizar(@PathVariable Long id, @Valid @RequestBody PedidoUpdateRequest request) {
        return service.actualizar(id, request);
    }

    @PatchMapping("/{id}/estado")
    public PedidoResponse cambiarEstado(@PathVariable Long id, @Valid @RequestBody EstadoRequest request) {
        return service.cambiarEstado(id, request.estado());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
