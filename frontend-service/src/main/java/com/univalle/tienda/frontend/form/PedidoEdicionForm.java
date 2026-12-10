package com.univalle.tienda.frontend.form;

/** Cambio de estado y observaciones de un pedido (PUT /api/pedidos/{id}). */
public class PedidoEdicionForm {
    private String estado;
    private String observaciones;

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
}
