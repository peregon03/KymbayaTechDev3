package com.univalle.tienda.inventario.service;

import com.univalle.tienda.inventario.dto.DescontarRequest;
import com.univalle.tienda.inventario.dto.MovimientoRequest;
import com.univalle.tienda.inventario.dto.MovimientoResponse;
import com.univalle.tienda.inventario.entity.MovimientoInventario;
import com.univalle.tienda.inventario.entity.Producto;
import com.univalle.tienda.inventario.entity.TipoMovimiento;
import com.univalle.tienda.inventario.exception.SolicitudInvalidaException;
import com.univalle.tienda.inventario.exception.StockInsuficienteException;
import com.univalle.tienda.inventario.mapper.MovimientoMapper;
import com.univalle.tienda.inventario.repository.MovimientoInventarioRepository;
import com.univalle.tienda.inventario.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventarioServiceImplTest {

    @Mock
    private MovimientoInventarioRepository movimientoRepository;
    @Mock
    private ProductoRepository productoRepository;

    private InventarioServiceImpl service;
    private Producto producto;

    @BeforeEach
    void setUp() {
        service = new InventarioServiceImpl(movimientoRepository, productoRepository, new MovimientoMapper());
        producto = new Producto();
        producto.setId(1L);
        producto.setCodigo("P001");
        producto.setNombre("Arroz");
        producto.setCategoria("Abarrotes");
        producto.setPrecio(new BigDecimal("4800.00"));
        producto.setStock(5);
        producto.setActivo(true);
    }

    @Test
    void descontarConStockSuficienteRestaYRegistraSalida() {
        when(productoRepository.findByIdParaActualizar(1L)).thenReturn(Optional.of(producto));
        when(movimientoRepository.save(any(MovimientoInventario.class))).thenAnswer(inv -> inv.getArgument(0));

        MovimientoResponse resp = service.descontar(new DescontarRequest(1L, 3, "Pedido #7"));

        assertThat(producto.getStock()).isEqualTo(2);
        assertThat(resp.tipo()).isEqualTo("SALIDA");
        assertThat(resp.cantidad()).isEqualTo(3);
        assertThat(resp.motivo()).isEqualTo("Pedido #7");
    }

    @Test
    void descontarSinStockSuficienteLanzaConflictoYNoModifica() {
        when(productoRepository.findByIdParaActualizar(1L)).thenReturn(Optional.of(producto));

        assertThatThrownBy(() -> service.descontar(new DescontarRequest(1L, 6, null)))
                .isInstanceOf(StockInsuficienteException.class)
                .hasMessageContaining("Stock insuficiente");
        assertThat(producto.getStock()).isEqualTo(5);
        verify(movimientoRepository, never()).save(any());
    }

    @Test
    void ajusteNegativoReduceStock() {
        when(productoRepository.findByIdParaActualizar(1L)).thenReturn(Optional.of(producto));
        when(movimientoRepository.save(any(MovimientoInventario.class))).thenAnswer(inv -> inv.getArgument(0));

        service.registrar(new MovimientoRequest(1L, TipoMovimiento.AJUSTE, -2, "Averiado"));

        assertThat(producto.getStock()).isEqualTo(3);
    }

    @Test
    void entradaConCantidadCeroEsInvalida() {
        assertThatThrownBy(() -> service.registrar(new MovimientoRequest(1L, TipoMovimiento.ENTRADA, 0, null)))
                .isInstanceOf(SolicitudInvalidaException.class);
    }
}
