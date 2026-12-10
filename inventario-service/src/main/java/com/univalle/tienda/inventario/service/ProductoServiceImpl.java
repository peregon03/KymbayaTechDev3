package com.univalle.tienda.inventario.service;

import com.univalle.tienda.inventario.dto.MovimientoResponse;
import com.univalle.tienda.inventario.dto.ProductoRequest;
import com.univalle.tienda.inventario.dto.ProductoResponse;
import com.univalle.tienda.inventario.entity.Producto;
import com.univalle.tienda.inventario.entity.TipoMovimiento;
import com.univalle.tienda.inventario.exception.ConflictoException;
import com.univalle.tienda.inventario.exception.RecursoNoEncontradoException;
import com.univalle.tienda.inventario.mapper.ProductoMapper;
import com.univalle.tienda.inventario.repository.ProductoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductoServiceImpl implements ProductoService {

    private static final Logger log = LoggerFactory.getLogger(ProductoServiceImpl.class);

    private final ProductoRepository repository;
    private final InventarioService inventarioService;
    private final ProductoMapper mapper;

    public ProductoServiceImpl(ProductoRepository repository, InventarioService inventarioService,
                               ProductoMapper mapper) {
        this.repository = repository;
        this.inventarioService = inventarioService;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> listar(String categoria, String nombre) {
        return repository.filtrar(vacioANull(categoria), vacioANull(nombre)).stream()
                .map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> categorias() {
        return repository.categorias();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoResponse obtener(Long id) {
        return mapper.toResponse(buscar(id));
    }

    @Override
    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        String codigo = request.codigo().trim().toUpperCase();
        if (repository.existsByCodigo(codigo)) {
            throw new ConflictoException("Ya existe un producto con el codigo " + codigo);
        }
        Producto p = new Producto();
        mapper.copiar(request, p);
        p.setStock(0);
        Producto guardado = repository.save(p);
        // El stock inicial queda registrado como un movimiento de ENTRADA.
        if (request.stock() > 0) {
            inventarioService.aplicar(guardado, TipoMovimiento.ENTRADA, request.stock(), "Stock inicial");
        }
        log.info("Producto creado id={} codigo={}", guardado.getId(), guardado.getCodigo());
        return mapper.toResponse(guardado);
    }

    @Override
    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        Producto p = repository.findByIdParaActualizar(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto con id " + id + " no existe"));
        String codigo = request.codigo().trim().toUpperCase();
        if (repository.existsByCodigoAndIdNot(codigo, id)) {
            throw new ConflictoException("Ya existe otro producto con el codigo " + codigo);
        }
        mapper.copiar(request, p);
        // Si cambia el stock desde el formulario, la diferencia se registra como AJUSTE.
        int diferencia = request.stock() - p.getStock();
        if (diferencia != 0) {
            inventarioService.aplicar(p, TipoMovimiento.AJUSTE, diferencia, "Ajuste desde edicion del producto");
        }
        return mapper.toResponse(repository.save(p));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Producto p = buscar(id);
        try {
            repository.delete(p);
            repository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictoException("No se puede eliminar el producto " + p.getNombre()
                    + " porque aparece en pedidos registrados. Puede marcarlo como inactivo.");
        }
        log.info("Producto eliminado id={}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoResponse> movimientos(Long productoId) {
        buscar(productoId);
        return inventarioService.listarMovimientos(productoId);
    }

    private Producto buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto con id " + id + " no existe"));
    }

    private String vacioANull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
