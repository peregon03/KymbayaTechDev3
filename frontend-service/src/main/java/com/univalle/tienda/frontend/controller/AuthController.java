package com.univalle.tienda.frontend.controller;

import com.univalle.tienda.frontend.client.ApiException;
import com.univalle.tienda.frontend.config.SesionUsuario;
import com.univalle.tienda.frontend.dto.LoginResponseDto;
import com.univalle.tienda.frontend.form.LoginForm;
import com.univalle.tienda.frontend.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String login(HttpSession session, Model model) {
        if (SesionUsuario.autenticado(session)) {
            return "redirect:/";
        }
        model.addAttribute("form", new LoginForm());
        return "login";
    }

    @PostMapping("/login")
    public String autenticar(@ModelAttribute("form") LoginForm form, HttpServletRequest request, Model model) {
        try {
            LoginResponseDto resp = authService.login(form);
            // Nueva sesion para evitar fijacion de sesion
            HttpSession anterior = request.getSession(false);
            if (anterior != null) {
                anterior.invalidate();
            }
            HttpSession session = request.getSession(true);
            session.setAttribute(SesionUsuario.TOKEN, resp.token);
            session.setAttribute(SesionUsuario.USUARIO, resp.username);
            session.setAttribute(SesionUsuario.ROL, resp.rol);
            return "redirect:/";
        } catch (ApiException e) {
            model.addAttribute("error", e.getStatus() == 401 || e.getStatus() == 400
                    ? "Usuario o contraseña incorrectos" : e.getMessage());
            form.setPassword(null);
            return "login";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?salida";
    }

    @GetMapping("/logout")
    public String logoutGet(HttpSession session) {
        return logout(session);
    }
}
