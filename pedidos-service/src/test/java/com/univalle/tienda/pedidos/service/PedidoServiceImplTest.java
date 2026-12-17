package com.univalle.tienda.pedidos.service;

import com.univalle.tienda.pedidos.client.InventarioClient;
import com.univalle.tienda.pedidos.client.UsuariosClient;
import com.univalle.tienda.pedidos.client.dto.ClienteRemoto;
import com.univalle.tienda.pedidos.client.dto.ProductoRemoto;
import com.univalle.tienda.pedidos.dto.ItemPedidoRequest;
import com.univalle.tienda.pedidos.dto.PedidoRequest;
import com.univalle.tienda.pedidos.dto.PedidoResponse;
import com.univalle.tienda.pedidos.entity.EstadoPedido;
import com.univalle.tienda.pedidos.entity.Pedido;
import com.univalle.tienda.pedidos.exception.ConflictoException;
import com.univalle.tienda.pedidos.mapper.PedidoMapper;
import com.univalle.tienda.pedidos.repository.PedidoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoServiceImplTest {

    @Mock
    private PedidoRepository repository;
    @Mock
    private UsuariosClient usuariosClient;
    @Mock
    private InventarioClient inventarioClient;

    private PedidoServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new PedidoServiceImpl(repository, usuariosClient, inventarioClient,
                new CalculadoraPedido(), new PedidoMapper());
        lenient().when(usuariosClient.obtenerCliente(1L))
                .thenReturn(new ClienteRemoto(1L, "Laura Gómez", "1107456789", "laura@correo.com"));
    }

    @Test
    void crearCalculaTotalYDescuentaStock() {
        when(inventarioClient.obtenerProducto(4L))
                .thenReturn(new ProductoRemoto(4L, "P004", "Café", new BigDecimal("16900.00"), 30, true));
        when(inventarioClient.obtenerProducto(1L))
                .thenReturn(new ProductoRemoto(1L, "P001", "Arroz", new BigDecimal("4800.00"), 120, true));
        when(repository.save(any(Pedido.class))).thenAnswer(inv -> {
            Pedido p = inv.getArgument(0);
            p.setId(50L);
            return p;
        });

        PedidoRequest request = new PedidoRequest(1L, "Prueba",
                List.of(new ItemPedidoRequest(4L, 2), new ItemPedidoRequest(1L, 1), new ItemPedidoRequest(1L, 2)));

        PedidoResponse resp = service.crear(request);

        // 2 x 16.900 + (1 + 2) x 4.800 = 33.800 + 14.400 = 48.200
        assertThat(resp.total()).isEqualByComparingTo("48200.00");
        assertThat(resp.estado()).isEqualTo(EstadoPedido.PENDIENTE.name());
        assertThat(resp.detalles()).hasSize(2);           // lineas del mismo producto agrupadas
        assertThat(resp.cantidadItems()).isEqualTo(5);
        verify(inventarioClient).descontar(4L, 2, "Pedido #50");
        verify(inventarioClient).descontar(1L, 3, "Pedido #50");
    }

    @Test
    void crearSinStockSuficienteLanzaConflictoYNoGuarda() {
        when(inventarioClient.obtenerProducto(8L))
                .thenReturn(new ProductoRemoto(8L, "P008", "Jugo Hit", new BigDecimal("4500.00"), 3, true));

        PedidoRequest request = new PedidoRequest(1L, null, List.of(new ItemPedidoRequest(8L, 5)));

        assertThatThrownBy(() -> service.crear(request))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("Stock insuficiente");
        verify(repository, never()).save(any());
        verify(inventarioClient, never()).descontar(anyLong(), anyInt(), anyString());
    }

    @Test
    void siFallaUnDescuentoSeCompensaYSeEliminaElPedido() {
        when(inventarioClient.obtenerProducto(4L))
                .thenReturn(new ProductoRemoto(4L, "P004", "Café", new BigDecimal("16900.00"), 30, true));
        when(inventarioClient.obtenerProducto(1L))
                .thenReturn(new ProductoRemoto(1L, "P001", "Arroz", new BigDecimal("4800.00"), 120, true));
        when(repository.save(any(Pedido.class))).thenAnswer(inv -> {
            Pedido p = inv.getArgument(0);
            p.setId(51L);
            return p;
        });
        // producto 4 se descuenta sin problemas
        lenient().doNothing().when(inventarioClient).descontar(eq(4L), anyInt(), anyString());
        // producto 1 falla → debe compensar lo ya descontado y eliminar el pedido
        lenient().doThrow(new ConflictoException("Stock insuficiente para Arroz"))
                .when(inventarioClient).descontar(eq(1L), anyInt(), anyString());

        PedidoRequest request = new PedidoRequest(1L, null,
                List.of(new ItemPedidoRequest(4L, 1), new ItemPedidoRequest(1L, 1)));

        assertThatThrownBy(() -> service.crear(request)).isInstanceOf(ConflictoException.class);
        verify(inventarioClient).devolver(4L, 1, "Reverso Pedido #51");
        verify(repository).deleteById(51L);
    }

    @Test
    void agruparItemsSumaCantidadesDelMismoProducto() {
        Map<Long, Integer> r = PedidoServiceImpl.agruparItems(List.of(
                new ItemPedidoRequest(1L, 2), new ItemPedidoRequest(2L, 1), new ItemPedidoRequest(1L, 4)));
        assertThat(r).containsEntry(1L, 6).containsEntry(2L, 1).hasSize(2);
    }
}
