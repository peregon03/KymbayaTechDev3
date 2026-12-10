package com.univalle.tienda.frontend.controller;

import com.univalle.tienda.frontend.dto.PedidoDto;
import com.univalle.tienda.frontend.dto.ProductoDto;
import com.univalle.tienda.frontend.service.ClienteService;
import com.univalle.tienda.frontend.service.PedidoService;
import com.univalle.tienda.frontend.service.ProductoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class DashboardController {

    private final ClienteService clienteService;
    private final ProductoService productoService;
    private final PedidoService pedidoService;

    public DashboardController(ClienteService clienteService, ProductoService productoService,
                               PedidoService pedidoService) {
        this.clienteService = clienteService;
        this.productoService = productoService;
        this.pedidoService = pedidoService;
    }

    @GetMapping("/")
    public String inicio(Model model) {
        List<ProductoDto> productos = productoService.listarTodos();
        List<PedidoDto> pedidos = pedidoService.listar(null);
        List<ProductoDto> stockBajo = productos.stream().filter(p -> p.stockBajo).toList();
        BigDecimal ventas = pedidos.stream()
                .filter(p -> !p.isCancelado())
                .map(p -> p.total)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("totalClientes", clienteService.listar(null).size());
        model.addAttribute("totalProductos", productos.size());
        model.addAttribute("totalPedidos", pedidos.size());
        model.addAttribute("totalStockBajo", stockBajo.size());
        model.addAttribute("pendientes", pedidos.stream().filter(p -> "PENDIENTE".equals(p.estado)).count());
        model.addAttribute("ventas", ventas);
        model.addAttribute("productosStockBajo", stockBajo);
        model.addAttribute("ultimosPedidos", pedidos.stream().limit(5).toList());
        return "index";
    }
}
