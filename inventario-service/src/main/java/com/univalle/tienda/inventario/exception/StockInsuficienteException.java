package com.univalle.tienda.inventario.exception;

/** Se responde con 409 Conflict. */
public class StockInsuficienteException extends ConflictoException {
    public StockInsuficienteException(String message) {
        super(message);
    }
}
