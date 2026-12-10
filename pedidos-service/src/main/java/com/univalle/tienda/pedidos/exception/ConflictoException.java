package com.univalle.tienda.pedidos.exception;

/** 409: duplicados, stock insuficiente o transiciones de estado no permitidas. */
public class ConflictoException extends RuntimeException {
    public ConflictoException(String message) {
        super(message);
    }
}
