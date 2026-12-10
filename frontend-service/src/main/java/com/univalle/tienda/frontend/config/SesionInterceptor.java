package com.univalle.tienda.frontend.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.support.RequestContextUtils;

/** Redirige al login si no hay sesion y protege la seccion de usuarios (solo ADMIN). */
@Component
public class SesionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        if (!SesionUsuario.autenticado(session)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (path.startsWith("/usuarios") && !SesionUsuario.esAdmin(session)) {
            FlashMap flash = RequestContextUtils.getOutputFlashMap(request);
            flash.put("error", "La gestion de usuarios es exclusiva del administrador");
            RequestContextUtils.saveOutputFlashMap("/", request, response);
            response.sendRedirect(request.getContextPath() + "/");
            return false;
        }
        return true;
    }
}
