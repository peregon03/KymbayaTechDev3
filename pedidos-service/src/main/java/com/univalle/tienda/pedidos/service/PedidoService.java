package com.univalle.tienda.pedidos.service;

import com.univalle.tienda.pedidos.dto.PedidoRequest;
import com.univalle.tienda.pedidos.dto.PedidoResponse;
import com.univalle.tienda.pedidos.dto.PedidoUpdateRequest;
import com.univalle.tienda.pedidos.entity.EstadoPedido;

import java.util.List;

public interface PedidoService {

    List<PedidoResponse> listar(EstadoPedido estado, Long clienteId);

    PedidoResponse obtener(Long id);

    PedidoResponse crear(PedidoRequest request);

    PedidoResponse actualizar(Long id, PedidoUpdateRequest request);

    PedidoResponse cambiarEstado(Long id, EstadoPedido estado);

    void eliminar(Long id);
}
