package com.univalle.tienda.inventario.service;

import com.univalle.tienda.inventario.dto.MovimientoResponse;
import com.univalle.tienda.inventario.dto.ProductoRequest;
import com.univalle.tienda.inventario.dto.ProductoResponse;

import java.util.List;

public interface ProductoService {

    List<ProductoResponse> listar(String categoria, String nombre);

    List<String> categorias();

    ProductoResponse obtener(Long id);

    ProductoResponse crear(ProductoRequest request);

    ProductoResponse actualizar(Long id, ProductoRequest request);

    void eliminar(Long id);

    List<MovimientoResponse> movimientos(Long productoId);
}
