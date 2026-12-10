package com.univalle.tienda.pedidos.mapper;

import com.univalle.tienda.pedidos.client.dto.ProductoRemoto;
import com.univalle.tienda.pedidos.dto.DetalleResponse;
import com.univalle.tienda.pedidos.dto.PedidoResponse;
import com.univalle.tienda.pedidos.entity.DetallePedido;
import com.univalle.tienda.pedidos.entity.Pedido;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class PedidoMapper {

    /**
     * @param clienteNombre nombre obtenido de usuarios-service
     * @param productos     productos obtenidos de inventario-service, indexados por id (puede estar vacio)
     */
    public PedidoResponse toResponse(Pedido p, String clienteNombre, Map<Long, ProductoRemoto> productos) {
        List<DetalleResponse> detalles = p.getDetalles().stream()
                .map(d -> toDetalle(d, productos.get(d.getProductoId())))
                .toList();
        int items = p.getDetalles().stream().mapToInt(DetallePedido::getCantidad).sum();
        return new PedidoResponse(p.getId(), p.getClienteId(), clienteNombre, p.getFecha(), p.getEstado().name(),
                p.getTotal(), p.getObservaciones(), items, detalles);
    }

    private DetalleResponse toDetalle(DetallePedido d, ProductoRemoto producto) {
        String codigo = producto != null ? producto.codigo() : null;
        String nombre = producto != null ? producto.nombre() : "Producto #" + d.getProductoId();
        return new DetalleResponse(d.getId(), d.getProductoId(), codigo, nombre, d.getCantidad(),
                d.getPrecioUnitario(), d.getSubtotal());
    }
}
