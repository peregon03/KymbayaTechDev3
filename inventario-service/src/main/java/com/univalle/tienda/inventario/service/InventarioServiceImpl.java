package com.univalle.tienda.inventario.service;

import com.univalle.tienda.inventario.dto.DescontarRequest;
import com.univalle.tienda.inventario.dto.MovimientoRequest;
import com.univalle.tienda.inventario.dto.MovimientoResponse;
import com.univalle.tienda.inventario.entity.MovimientoInventario;
import com.univalle.tienda.inventario.entity.Producto;
import com.univalle.tienda.inventario.entity.TipoMovimiento;
import com.univalle.tienda.inventario.exception.ConflictoException;
import com.univalle.tienda.inventario.exception.RecursoNoEncontradoException;
import com.univalle.tienda.inventario.exception.SolicitudInvalidaException;
import com.univalle.tienda.inventario.exception.StockInsuficienteException;
import com.univalle.tienda.inventario.mapper.MovimientoMapper;
import com.univalle.tienda.inventario.repository.MovimientoInventarioRepository;
import com.univalle.tienda.inventario.repository.ProductoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InventarioServiceImpl implements InventarioService {

    private static final Logger log = LoggerFactory.getLogger(InventarioServiceImpl.class);

    private final MovimientoInventarioRepository movimientoRepository;
    private final ProductoRepository productoRepository;
    private final MovimientoMapper mapper;

    public InventarioServiceImpl(MovimientoInventarioRepository movimientoRepository,
                                 ProductoRepository productoRepository, MovimientoMapper mapper) {
        this.movimientoRepository = movimientoRepository;
        this.productoRepository = productoRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoResponse> listarMovimientos(Long productoId) {
        List<MovimientoInventario> lista = productoId == null
                ? movimientoRepository.findAllByOrderByFechaDescIdDesc()
                : movimientoRepository.findByProductoIdOrderByFechaDescIdDesc(productoId);
        return lista.stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional
    public MovimientoResponse registrar(MovimientoRequest request) {
        validarCantidad(request.tipo(), request.cantidad());
        Producto producto = bloquearProducto(request.productoId());
        MovimientoInventario m = aplicar(producto, request.tipo(), request.cantidad(), request.motivo());
        return mapper.toResponse(m);
    }

    @Override
    @Transactional
    public MovimientoResponse descontar(DescontarRequest request) {
        Producto producto = bloquearProducto(request.productoId());
        if (!producto.isActivo()) {
            throw new ConflictoException("El producto " + producto.getNombre() + " esta inactivo");
        }
        String motivo = request.motivo() == null || request.motivo().isBlank() ? "Venta (pedido)" : request.motivo();
        MovimientoInventario m = aplicar(producto, TipoMovimiento.SALIDA, request.cantidad(), motivo);
        return mapper.toResponse(m);
    }

    @Override
    @Transactional
    public void eliminarMovimiento(Long id) {
        MovimientoInventario m = movimientoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Movimiento con id " + id + " no existe"));
        Producto producto = bloquearProducto(m.getProducto().getId());
        int nuevoStock = producto.getStock() - m.getTipo().variacion(m.getCantidad());
        if (nuevoStock < 0) {
            throw new ConflictoException("No se puede eliminar el movimiento: el stock de "
                    + producto.getNombre() + " quedaria negativo");
        }
        producto.setStock(nuevoStock);
        productoRepository.save(producto);
        movimientoRepository.delete(m);
        log.info("Movimiento {} eliminado; stock de producto {} = {}", id, producto.getId(), nuevoStock);
    }

    @Override
    @Transactional
    public MovimientoInventario aplicar(Producto producto, TipoMovimiento tipo, int cantidad, String motivo) {
        int nuevoStock = producto.getStock() + tipo.variacion(cantidad);
        if (nuevoStock < 0) {
            throw new StockInsuficienteException("Stock insuficiente para " + producto.getNombre()
                    + ": disponible " + producto.getStock() + ", solicitado " + Math.abs(cantidad));
        }
        producto.setStock(nuevoStock);
        productoRepository.save(producto);

        MovimientoInventario m = new MovimientoInventario();
        m.setProducto(producto);
        m.setTipo(tipo);
        m.setCantidad(cantidad);
        m.setMotivo(motivo == null || motivo.isBlank() ? null : motivo.trim());
        MovimientoInventario guardado = movimientoRepository.save(m);
        log.info("Movimiento {} de {} sobre producto {}; stock resultante {}", tipo, cantidad, producto.getId(), nuevoStock);
        return guardado;
    }

    private void validarCantidad(TipoMovimiento tipo, Integer cantidad) {
        if (tipo == TipoMovimiento.AJUSTE) {
            if (cantidad == 0) {
                throw new SolicitudInvalidaException("cantidad: un ajuste debe ser distinto de cero");
            }
        } else if (cantidad <= 0) {
            throw new SolicitudInvalidaException("cantidad: para " + tipo + " la cantidad debe ser mayor que cero");
        }
    }

    private Producto bloquearProducto(Long id) {
        return productoRepository.findByIdParaActualizar(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto con id " + id + " no existe"));
    }
}
