package com.univalle.tienda.frontend.controller;

import com.univalle.tienda.frontend.client.ApiException;
import com.univalle.tienda.frontend.client.SesionExpiradaException;
import com.univalle.tienda.frontend.config.SesionUsuario;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Datos comunes del layout (usuario, rol) y manejo de errores del API. */
@ControllerAdvice
public class GlobalControllerAdvice {

    @ModelAttribute
    public void datosDeSesion(HttpSession session, Model model) {
        model.addAttribute("usuarioActual", session.getAttribute(SesionUsuario.USUARIO));
        model.addAttribute("rolActual", session.getAttribute(SesionUsuario.ROL));
        model.addAttribute("esAdmin", SesionUsuario.esAdmin(session));
    }

    @ExceptionHandler(SesionExpiradaException.class)
    public String sesionExpirada(HttpSession session) {
        session.invalidate();
        return "redirect:/login?expirada";
    }

    /** Errores del API al cargar una pagina (los formularios manejan sus propios errores). */
    @ExceptionHandler(ApiException.class)
    public String errorApi(ApiException ex, Model model, HttpServletResponse response, HttpSession session) {
        datosDeSesion(session, model);
        response.setStatus(ex.getStatus() >= 400 ? ex.getStatus() : 500);
        model.addAttribute("status", ex.getStatus());
        model.addAttribute("mensaje", ex.getMessage());
        return "error";
    }
}
