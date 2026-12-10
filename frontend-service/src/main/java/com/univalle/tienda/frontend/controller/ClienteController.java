package com.univalle.tienda.frontend.controller;

import com.univalle.tienda.frontend.client.ApiException;
import com.univalle.tienda.frontend.config.SesionUsuario;
import com.univalle.tienda.frontend.dto.ClienteDto;
import com.univalle.tienda.frontend.dto.UsuarioDto;
import com.univalle.tienda.frontend.form.ClienteForm;
import com.univalle.tienda.frontend.service.ClienteService;
import com.univalle.tienda.frontend.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;
    private final UsuarioService usuarioService;

    public ClienteController(ClienteService clienteService, UsuarioService usuarioService) {
        this.clienteService = clienteService;
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String lista(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("clientes", clienteService.listar(q));
        model.addAttribute("q", q);
        return "clientes/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model, HttpSession session) {
        model.addAttribute("form", new ClienteForm());
        cargarVendedores(model, session);
        return "clientes/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model, HttpSession session) {
        ClienteDto cliente = clienteService.obtener(id);
        model.addAttribute("form", ClienteForm.desde(cliente));
        model.addAttribute("vendedorActual", cliente.usuarioUsername);
        cargarVendedores(model, session);
        return "clientes/form";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("form") ClienteForm form, Model model, HttpSession session,
                          RedirectAttributes ra) {
        boolean nuevo = form.getId() == null;
        try {
            ClienteDto c = clienteService.guardar(form);
            ra.addFlashAttribute("exito", "Cliente " + c.nombreCompleto + (nuevo ? " registrado" : " actualizado")
                    + " correctamente");
            return "redirect:/clientes";
        } catch (ApiException e) {
            model.addAttribute("error", e.getMessage());
            cargarVendedores(model, session);
            return "clientes/form";
        }
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            clienteService.eliminar(id);
            ra.addFlashAttribute("exito", "Cliente eliminado");
        } catch (ApiException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/clientes";
    }

    /** La lista de usuarios solo la puede consultar el ADMIN (el gateway protege /api/usuarios). */
    private void cargarVendedores(Model model, HttpSession session) {
        List<UsuarioDto> vendedores = List.of();
        if (SesionUsuario.esAdmin(session)) {
            vendedores = usuarioService.listar().stream().filter(u -> u.activo).toList();
        }
        model.addAttribute("vendedores", vendedores);
    }
}
