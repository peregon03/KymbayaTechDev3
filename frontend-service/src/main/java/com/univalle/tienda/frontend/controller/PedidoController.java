package com.univalle.tienda.frontend.controller;

import com.univalle.tienda.frontend.client.ApiException;
import com.univalle.tienda.frontend.dto.PedidoDto;
import com.univalle.tienda.frontend.form.PedidoEdicionForm;
import com.univalle.tienda.frontend.form.PedidoForm;
import com.univalle.tienda.frontend.service.ClienteService;
import com.univalle.tienda.frontend.service.PedidoService;
import com.univalle.tienda.frontend.service.ProductoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/pedidos")
public class PedidoController {

    static final List<String> ESTADOS = List.of("PENDIENTE", "PAGADO", "ENVIADO", "CANCELADO");

    private final PedidoService pedidoService;
    private final ClienteService clienteService;
    private final ProductoService productoService;

    public PedidoController(PedidoService pedidoService, ClienteService clienteService,
                            ProductoService productoService) {
        this.pedidoService = pedidoService;
        this.clienteService = clienteService;
        this.productoService = productoService;
    }

    @GetMapping
    public String lista(@RequestParam(required = false) String estado, Model model) {
        model.addAttribute("pedidos", pedidoService.listar(estado));
        model.addAttribute("estados", ESTADOS);
        model.addAttribute("estado", estado);
        return "pedidos/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(@RequestParam(required = false) Long clienteId, Model model) {
        PedidoForm form = new PedidoForm();
        form.setClienteId(clienteId);
        model.addAttribute("form", form);
        cargarListas(model);
        return "pedidos/form";
    }

    @PostMapping
    public String crear(@ModelAttribute("form") PedidoForm form, Model model, RedirectAttributes ra) {
        try {
            PedidoDto p = pedidoService.crear(form);
            ra.addFlashAttribute("exito", "Pedido #" + p.id + " creado correctamente. Se descontó el stock.");
            return "redirect:/pedidos/" + p.id;
        } catch (ApiException e) {
            model.addAttribute("error", e.getMessage());
            cargarListas(model);
            return "pedidos/form";
        }
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        PedidoDto pedido = pedidoService.obtener(id);
        PedidoEdicionForm edicion = new PedidoEdicionForm();
        edicion.setEstado(pedido.estado);
        edicion.setObservaciones(pedido.observaciones);
        model.addAttribute("pedido", pedido);
        model.addAttribute("edicion", edicion);
        model.addAttribute("estados", ESTADOS);
        return "pedidos/detalle";
    }

    /** PUT /api/pedidos/{id}: estado + observaciones. */
    @PostMapping("/{id}/actualizar")
    public String actualizar(@PathVariable Long id, @ModelAttribute PedidoEdicionForm edicion, RedirectAttributes ra) {
        try {
            pedidoService.actualizar(id, edicion);
            ra.addFlashAttribute("exito", "Pedido actualizado");
        } catch (ApiException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/pedidos/" + id;
    }

    /** PATCH /api/pedidos/{id}/estado: botones rapidos de cambio de estado. */
    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, @RequestParam String estado, RedirectAttributes ra) {
        try {
            pedidoService.cambiarEstado(id, estado);
            ra.addFlashAttribute("exito", "Pedido #" + id + " marcado como " + estado
                    + ("CANCELADO".equals(estado) ? " (stock devuelto al inventario)" : ""));
        } catch (ApiException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/pedidos/" + id;
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            pedidoService.eliminar(id);
            ra.addFlashAttribute("exito", "Pedido #" + id + " eliminado");
        } catch (ApiException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/pedidos/" + id;
        }
        return "redirect:/pedidos";
    }

    private void cargarListas(Model model) {
        model.addAttribute("clientes", clienteService.listar(null));
        model.addAttribute("productos", productoService.listarTodos().stream().filter(p -> p.activo).toList());
    }
}
