package com.univalle.tienda.frontend.controller;

import com.univalle.tienda.frontend.client.ApiException;
import com.univalle.tienda.frontend.dto.MovimientoDto;
import com.univalle.tienda.frontend.form.MovimientoForm;
import com.univalle.tienda.frontend.service.InventarioService;
import com.univalle.tienda.frontend.service.ProductoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/inventario")
public class InventarioController {

    private final InventarioService inventarioService;
    private final ProductoService productoService;

    public InventarioController(InventarioService inventarioService, ProductoService productoService) {
        this.inventarioService = inventarioService;
        this.productoService = productoService;
    }

    @GetMapping
    public String lista(@RequestParam(required = false) Long productoId, Model model) {
        if (!model.containsAttribute("form")) {
            MovimientoForm form = new MovimientoForm();
            form.setProductoId(productoId);
            model.addAttribute("form", form);
        }
        model.addAttribute("movimientos", inventarioService.movimientos(productoId));
        model.addAttribute("productos", productoService.listarTodos());
        model.addAttribute("productoId", productoId);
        return "inventario/lista";
    }

    @PostMapping("/movimientos")
    public String registrar(@ModelAttribute("form") MovimientoForm form, RedirectAttributes ra) {
        try {
            MovimientoDto m = inventarioService.registrar(form);
            ra.addFlashAttribute("exito", "Movimiento " + m.tipo + " registrado. Stock actual de "
                    + m.productoNombre + ": " + m.stockActual);
        } catch (ApiException e) {
            ra.addFlashAttribute("error", e.getMessage());
            ra.addFlashAttribute("form", form);
        }
        return "redirect:/inventario";
    }

    @PostMapping("/movimientos/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            inventarioService.eliminar(id);
            ra.addFlashAttribute("exito", "Movimiento eliminado y stock revertido");
        } catch (ApiException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/inventario";
    }
}
