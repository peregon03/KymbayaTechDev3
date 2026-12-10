package com.univalle.tienda.pedidos.service;

import com.univalle.tienda.pedidos.client.InventarioClient;
import com.univalle.tienda.pedidos.client.UsuariosClient;
import com.univalle.tienda.pedidos.client.dto.ClienteRemoto;
import com.univalle.tienda.pedidos.client.dto.ProductoRemoto;
import com.univalle.tienda.pedidos.dto.ItemPedidoRequest;
import com.univalle.tienda.pedidos.dto.PedidoRequest;
import com.univalle.tienda.pedidos.dto.PedidoResponse;
import com.univalle.tienda.pedidos.dto.PedidoUpdateRequest;
import com.univalle.tienda.pedidos.entity.DetallePedido;
import com.univalle.tienda.pedidos.entity.EstadoPedido;
import com.univalle.tienda.pedidos.entity.Pedido;
import com.univalle.tienda.pedidos.exception.ConflictoException;
import com.univalle.tienda.pedidos.exception.RecursoNoEncontradoException;
import com.univalle.tienda.pedidos.mapper.PedidoMapper;
import com.univalle.tienda.pedidos.repository.PedidoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PedidoServiceImpl implements PedidoService {

    private static final Logger log = LoggerFactory.getLogger(PedidoServiceImpl.class);

    private final PedidoRepository repository;
    private final UsuariosClient usuariosClient;
    private final InventarioClient inventarioClient;
    private final CalculadoraPedido calculadora;
    private final PedidoMapper mapper;

    public PedidoServiceImpl(PedidoRepository repository, UsuariosClient usuariosClient,
                             InventarioClient inventarioClient, CalculadoraPedido calculadora, PedidoMapper mapper) {
        this.repository = repository;
        this.usuariosClient = usuariosClient;
        this.inventarioClient = inventarioClient;
        this.calculadora = calculadora;
        this.mapper = mapper;
    }

    // ------------------------------------------------------------------ consultas

    @Override
    @Transactional(readOnly = true)
    public List<PedidoResponse> listar(EstadoPedido estado, Long clienteId) {
        List<Pedido> pedidos = repository.filtrar(estado, clienteId);
        Map<Long, String> nombresClientes = nombresDeClientes();
        Map<Long, ProductoRemoto> productos = productosPorId();
        return pedidos.stream()
                .map(p -> mapper.toResponse(p,
                        nombresClientes.getOrDefault(p.getClienteId(), "Cliente #" + p.getClienteId()), productos))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PedidoResponse obtener(Long id) {
        Pedido pedido = buscar(id);
        return mapper.toResponse(pedido, nombreDeCliente(pedido.getClienteId()), productosPorId());
    }

    // ------------------------------------------------------------------ creacion

    /**
     * Flujo de creacion (no se abre una transaccion larga para no bloquear filas de producto
     * mientras se llama a inventario-service):
     * 1. valida el cliente en usuarios-service,
     * 2. consulta precio y stock de cada producto en inventario-service,
     * 3. calcula subtotales y total y guarda pedido + detalles,
     * 4. descuenta el stock (inventario-service registra una SALIDA por producto).
     * Si un descuento falla, se compensa: se devuelve lo ya descontado y se elimina el pedido.
     */
    @Override
    public PedidoResponse crear(PedidoRequest request) {
        ClienteRemoto cliente = usuariosClient.obtenerCliente(request.clienteId());

        Map<Long, Integer> cantidades = agruparItems(request.items());
        Map<Long, ProductoRemoto> productos = new LinkedHashMap<>();
        for (Map.Entry<Long, Integer> item : cantidades.entrySet()) {
            ProductoRemoto producto = inventarioClient.obtenerProducto(item.getKey());
            if (!producto.activo()) {
                throw new ConflictoException("El producto " + producto.nombre() + " esta inactivo");
            }
            if (producto.stock() < item.getValue()) {
                throw new ConflictoException("Stock insuficiente para " + producto.nombre()
                        + ": disponible " + producto.stock() + ", solicitado " + item.getValue());
            }
            productos.put(producto.id(), producto);
        }

        Pedido pedido = new Pedido();
        pedido.setClienteId(cliente.id());
        pedido.setEstado(EstadoPedido.PENDIENTE);
        pedido.setObservaciones(limpiar(request.observaciones()));
        for (Map.Entry<Long, Integer> item : cantidades.entrySet()) {
            ProductoRemoto producto = productos.get(item.getKey());
            DetallePedido d = new DetallePedido();
            d.setProductoId(producto.id());
            d.setCantidad(item.getValue());
            d.setPrecioUnitario(producto.precio());
            d.setSubtotal(calculadora.subtotal(producto.precio(), item.getValue()));
            pedido.agregarDetalle(d);
        }
        pedido.setTotal(calculadora.total(pedido.getDetalles()));
        Pedido guardado = repository.save(pedido);

        descontarStockConCompensacion(guardado);
        log.info("Pedido {} creado para cliente {} por {}", guardado.getId(), cliente.id(), guardado.getTotal());
        return mapper.toResponse(guardado, cliente.nombreCompleto(), productos);
    }

    private void descontarStockConCompensacion(Pedido pedido) {
        String motivo = "Pedido #" + pedido.getId();
        List<DetallePedido> descontados = new ArrayList<>();
        try {
            for (DetallePedido d : pedido.getDetalles()) {
                inventarioClient.descontar(d.getProductoId(), d.getCantidad(), motivo);
                descontados.add(d);
            }
        } catch (RuntimeException ex) {
            log.warn("Fallo al descontar stock del pedido {}: {}. Se compensa.", pedido.getId(), ex.getMessage());
            for (DetallePedido d : descontados) {
                try {
                    inventarioClient.devolver(d.getProductoId(), d.getCantidad(), "Reverso " + motivo);
                } catch (RuntimeException e) {
                    log.error("No se pudo revertir el descuento del producto {} del pedido {}",
                            d.getProductoId(), pedido.getId(), e);
                }
            }
            repository.deleteById(pedido.getId());
            throw ex;
        }
    }

    // ------------------------------------------------------------------ actualizacion

    @Override
    @Transactional
    public PedidoResponse actualizar(Long id, PedidoUpdateRequest request) {
        Pedido pedido = buscar(id);
        aplicarEstado(pedido, request.estado());
        pedido.setObservaciones(limpiar(request.observaciones()));
        Pedido guardado = repository.save(pedido);
        return mapper.toResponse(guardado, nombreDeCliente(guardado.getClienteId()), productosPorId());
    }

    @Override
    @Transactional
    public PedidoResponse cambiarEstado(Long id, EstadoPedido estado) {
        Pedido pedido = buscar(id);
        aplicarEstado(pedido, estado);
        Pedido guardado = repository.save(pedido);
        return mapper.toResponse(guardado, nombreDeCliente(guardado.getClienteId()), productosPorId());
    }

    /** Un pedido CANCELADO ya no cambia de estado; al cancelar se devuelve el stock. */
    private void aplicarEstado(Pedido pedido, EstadoPedido nuevo) {
        EstadoPedido actual = pedido.getEstado();
        if (actual == nuevo) {
            return;
        }
        if (actual == EstadoPedido.CANCELADO) {
            throw new ConflictoException("El pedido " + pedido.getId() + " esta cancelado y no puede cambiar de estado");
        }
        if (nuevo == EstadoPedido.CANCELADO) {
            devolverStock(pedido, "Cancelacion pedido #" + pedido.getId());
        }
        pedido.setEstado(nuevo);
        log.info("Pedido {}: {} -> {}", pedido.getId(), actual, nuevo);
    }

    // ------------------------------------------------------------------ eliminacion

    /** Si el pedido estaba PENDIENTE se devuelve el stock con un movimiento de ENTRADA. */
    @Override
    @Transactional
    public void eliminar(Long id) {
        Pedido pedido = buscar(id);
        if (pedido.getEstado() == EstadoPedido.PENDIENTE) {
            devolverStock(pedido, "Eliminacion pedido #" + id);
        }
        repository.delete(pedido);
        log.info("Pedido {} eliminado", id);
    }

    // ------------------------------------------------------------------ utilidades

    private void devolverStock(Pedido pedido, String motivo) {
        for (DetallePedido d : pedido.getDetalles()) {
            inventarioClient.devolver(d.getProductoId(), d.getCantidad(), motivo);
        }
    }

    /** Une lineas repetidas del mismo producto sumando sus cantidades. */
    static Map<Long, Integer> agruparItems(List<ItemPedidoRequest> items) {
        Map<Long, Integer> resultado = new LinkedHashMap<>();
        for (ItemPedidoRequest item : items) {
            resultado.merge(item.productoId(), item.cantidad(), Integer::sum);
        }
        return resultado;
    }

    private Pedido buscar(Long id) {
        return repository.findWithDetallesById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pedido con id " + id + " no existe"));
    }

    private String nombreDeCliente(Long clienteId) {
        try {
            return usuariosClient.obtenerCliente(clienteId).nombreCompleto();
        } catch (RuntimeException e) {
            log.warn("No se pudo obtener el cliente {}: {}", clienteId, e.getMessage());
            return "Cliente #" + clienteId;
        }
    }

    private Map<Long, String> nombresDeClientes() {
        try {
            return usuariosClient.listarClientes().stream()
                    .collect(Collectors.toMap(ClienteRemoto::id, ClienteRemoto::nombreCompleto, (a, b) -> a));
        } catch (RuntimeException e) {
            log.warn("No se pudo obtener la lista de clientes: {}", e.getMessage());
            return Map.of();
        }
    }

    private Map<Long, ProductoRemoto> productosPorId() {
        try {
            return inventarioClient.listarProductos().stream()
                    .collect(Collectors.toMap(ProductoRemoto::id, Function.identity(), (a, b) -> a));
        } catch (RuntimeException e) {
            log.warn("No se pudo obtener la lista de productos: {}", e.getMessage());
            return Map.of();
        }
    }

    private String limpiar(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
