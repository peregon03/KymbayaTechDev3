package com.univalle.tienda.frontend.config;

import jakarta.servlet.http.HttpSession;

/** Nombres de los atributos guardados en la HttpSession tras el login. */
public final class SesionUsuario {

    public static final String TOKEN = "token";
    public static final String USUARIO = "usuario";
    public static final String ROL = "rol";

    private SesionUsuario() {
    }

    public static boolean autenticado(HttpSession session) {
        return session != null && session.getAttribute(TOKEN) != null;
    }

    public static boolean esAdmin(HttpSession session) {
        return session != null && "ADMIN".equals(session.getAttribute(ROL));
    }
}
