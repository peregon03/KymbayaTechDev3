package com.univalle.tienda.frontend.client;

/** El gateway respondio 401: el token no existe, es invalido o vencio. */
public class SesionExpiradaException extends RuntimeException {
    public SesionExpiradaException() {
        super("La sesion expiro. Inicie sesion nuevamente.");
    }
}
