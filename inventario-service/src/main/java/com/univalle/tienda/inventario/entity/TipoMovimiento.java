package com.univalle.tienda.inventario.entity;

/**
 * ENTRADA suma la cantidad al stock, SALIDA la resta y AJUSTE aplica una
 * correccion con signo (positiva o negativa).
 */
public enum TipoMovimiento {
    ENTRADA,
    SALIDA,
    AJUSTE;

    /** Variacion que produce el movimiento sobre el stock. */
    public int variacion(int cantidad) {
        return switch (this) {
            case ENTRADA -> cantidad;
            case SALIDA -> -cantidad;
            case AJUSTE -> cantidad;
        };
    }
}
