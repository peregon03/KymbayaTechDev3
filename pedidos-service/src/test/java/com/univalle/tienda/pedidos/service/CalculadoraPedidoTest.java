package com.univalle.tienda.pedidos.service;

import com.univalle.tienda.pedidos.entity.DetallePedido;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CalculadoraPedidoTest {

    private final CalculadoraPedido calculadora = new CalculadoraPedido();

    @Test
    void subtotalEsPrecioPorCantidad() {
        assertThat(calculadora.subtotal(new BigDecimal("16900.00"), 2)).isEqualByComparingTo("33800.00");
    }

    @Test
    void totalSumaLosSubtotales() {
        // Mismos valores del pedido 1 de init.sql: 33.800 + 14.400 + 18.400 = 66.600
        List<DetallePedido> detalles = List.of(
                detalle("16900.00", 2), detalle("4800.00", 3), detalle("4600.00", 4));

        assertThat(calculadora.total(detalles)).isEqualByComparingTo("66600.00");
    }

    @Test
    void totalDeListaVaciaEsCero() {
        assertThat(calculadora.total(List.of())).isEqualByComparingTo("0");
    }

    @Test
    void cantidadCeroNoEsValida() {
        assertThatThrownBy(() -> calculadora.subtotal(BigDecimal.TEN, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private DetallePedido detalle(String precio, int cantidad) {
        DetallePedido d = new DetallePedido();
        d.setPrecioUnitario(new BigDecimal(precio));
        d.setCantidad(cantidad);
        d.setSubtotal(calculadora.subtotal(new BigDecimal(precio), cantidad));
        return d;
    }
}
