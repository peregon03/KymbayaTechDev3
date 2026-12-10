package com.univalle.tienda.inventario.controller;

import com.univalle.tienda.inventario.dto.DescontarRequest;
import com.univalle.tienda.inventario.dto.MovimientoRequest;
import com.univalle.tienda.inventario.dto.MovimientoResponse;
import com.univalle.tienda.inventario.service.InventarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventario")
public class InventarioController {

    private final InventarioService service;

    public InventarioController(InventarioService service) {
        this.service = service;
    }

    @GetMapping("/movimientos")
    public List<MovimientoResponse> listar(@RequestParam(required = false) Long productoId) {
        return service.listarMovimientos(productoId);
    }

    /** Registra ENTRADA / SALIDA / AJUSTE y actualiza el stock del producto. */
    @PostMapping("/movimientos")
    @ResponseStatus(HttpStatus.CREATED)
    public MovimientoResponse registrar(@Valid @RequestBody MovimientoRequest request) {
        return service.registrar(request);
    }

    /** Elimina el movimiento y revierte su efecto sobre el stock. */
    @DeleteMapping("/movimientos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminarMovimiento(id);
    }

    /** Usado por pedidos-service. Responde 409 si no hay stock suficiente. */
    @PostMapping("/descontar")
    public MovimientoResponse descontar(@Valid @RequestBody DescontarRequest request) {
        return service.descontar(request);
    }
}
