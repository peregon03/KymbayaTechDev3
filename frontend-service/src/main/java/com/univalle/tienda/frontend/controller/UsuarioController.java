package com.univalle.tienda.frontend.controller;

import com.univalle.tienda.frontend.client.ApiException;
import com.univalle.tienda.frontend.dto.UsuarioDto;
import com.univalle.tienda.frontend.form.UsuarioForm;
import com.univalle.tienda.frontend.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Gestion de usuarios: solo ADMIN (lo verifican el SesionInterceptor y el api-gateway). */
@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String lista(Model model) {
        model.addAttribute("usuarios", usuarioService.listar());
        return "usuarios/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("form", new UsuarioForm());
        return "usuarios/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("form", UsuarioForm.desde(usuarioService.obtener(id)));
        return "usuarios/form";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("form") UsuarioForm form, Model model, RedirectAttributes ra) {
        boolean nuevo = form.getId() == null;
        try {
            UsuarioDto u = usuarioService.guardar(form);
            ra.addFlashAttribute("exito", "Usuario " + u.username + (nuevo ? " creado" : " actualizado"));
            return "redirect:/usuarios";
        } catch (ApiException e) {
            model.addAttribute("error", e.getMessage());
            form.setPassword(null);
            return "usuarios/form";
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, @SessionAttribute(name = "usuario", required = false) String actual,
                           RedirectAttributes ra) {
        try {
            UsuarioDto u = usuarioService.obtener(id);
            if (u.username.equals(actual)) {
                ra.addFlashAttribute("error", "No puede eliminar el usuario con el que inició sesión");
                return "redirect:/usuarios";
            }
            usuarioService.eliminar(id);
            ra.addFlashAttribute("exito", "Usuario eliminado");
        } catch (ApiException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuarios";
    }
}
