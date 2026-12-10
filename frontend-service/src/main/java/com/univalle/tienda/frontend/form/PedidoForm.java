package com.univalle.tienda.frontend.form;

import java.util.ArrayList;
import java.util.List;

/**
 * Nuevo pedido. Cada linea del formulario envia un "productoId" y una "cantidad";
 * Spring las recibe como dos listas paralelas.
 */
public class PedidoForm {
    private Long clienteId;
    private String observaciones;
    private List<Long> productoId = new ArrayList<>();
    private List<Integer> cantidad = new ArrayList<>();

    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
    public List<Long> getProductoId() { return productoId; }
    public void setProductoId(List<Long> productoId) { this.productoId = productoId; }
    public List<Integer> getCantidad() { return cantidad; }
    public void setCantidad(List<Integer> cantidad) { this.cantidad = cantidad; }

    /** Cantidad de la linea i (o 1 si no viene). Usado por la plantilla al re-mostrar el formulario. */
    public Integer cantidadEn(int i) {
        return i < cantidad.size() && cantidad.get(i) != null ? cantidad.get(i) : 1;
    }
}
