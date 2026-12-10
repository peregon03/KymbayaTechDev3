package com.univalle.tienda.inventario.controller;

import com.univalle.tienda.inventario.dto.MovimientoResponse;
import com.univalle.tienda.inventario.dto.ProductoRequest;
import com.univalle.tienda.inventario.dto.ProductoResponse;
import com.univalle.tienda.inventario.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService service;

    public ProductoController(ProductoService service) {
        this.service = service;
    }

    /** Lista productos; filtros opcionales por categoria exacta y por nombre (contiene). */
    @GetMapping
    public List<ProductoResponse> listar(@RequestParam(required = false) String categoria,
                                         @RequestParam(required = false) String nombre) {
        return service.listar(categoria, nombre);
    }

    @GetMapping("/categorias")
    public List<String> categorias() {
        return service.categorias();
    }

    @GetMapping("/{id}")
    public ProductoResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @GetMapping("/{id}/movimientos")
    public List<MovimientoResponse> movimientos(@PathVariable Long id) {
        return service.movimientos(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoResponse crear(@Valid @RequestBody ProductoRequest request) {
        return service.crear(request);
    }

    @PutMapping("/{id}")
    public ProductoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
