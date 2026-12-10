package com.univalle.tienda.frontend.controller;

import com.univalle.tienda.frontend.client.ApiException;
import com.univalle.tienda.frontend.dto.ProductoDto;
import com.univalle.tienda.frontend.form.ProductoForm;
import com.univalle.tienda.frontend.service.ProductoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    public String lista(@RequestParam(required = false) String categoria,
                        @RequestParam(required = false) String nombre, Model model) {
        model.addAttribute("productos", productoService.listar(categoria, nombre));
        model.addAttribute("categorias", productoService.categorias());
        model.addAttribute("categoria", categoria);
        model.addAttribute("nombre", nombre);
        return "productos/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("form", new ProductoForm());
        model.addAttribute("categorias", productoService.categorias());
        return "productos/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("form", ProductoForm.desde(productoService.obtener(id)));
        model.addAttribute("categorias", productoService.categorias());
        return "productos/form";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("form") ProductoForm form, Model model, RedirectAttributes ra) {
        boolean nuevo = form.getId() == null;
        try {
            ProductoDto p = productoService.guardar(form);
            ra.addFlashAttribute("exito", "Producto " + p.nombre + (nuevo ? " registrado" : " actualizado")
                    + " correctamente");
            return "redirect:/productos";
        } catch (ApiException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("categorias", productoService.categorias());
            return "productos/form";
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            productoService.eliminar(id);
            ra.addFlashAttribute("exito", "Producto eliminado");
        } catch (ApiException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/productos";
    }
}
