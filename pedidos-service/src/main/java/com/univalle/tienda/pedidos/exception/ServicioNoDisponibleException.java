package com.univalle.tienda.pedidos.exception;

/** 503: otro microservicio no responde o devolvio un error inesperado. */
public class ServicioNoDisponibleException extends RuntimeException {
    public ServicioNoDisponibleException(String message, Throwable cause) {
        super(message, cause);
    }
}
