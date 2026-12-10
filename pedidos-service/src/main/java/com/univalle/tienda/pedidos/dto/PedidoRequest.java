package com.univalle.tienda.pedidos.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PedidoRequest(
        @NotNull(message = "El cliente es obligatorio") Long clienteId,
        @Size(max = 255, message = "Las observaciones no pueden superar 255 caracteres") String observaciones,
        @NotEmpty(message = "El pedido debe tener al menos un producto") List<@Valid ItemPedidoRequest> items) {
}
