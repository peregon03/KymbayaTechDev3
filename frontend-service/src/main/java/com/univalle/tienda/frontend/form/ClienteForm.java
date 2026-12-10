package com.univalle.tienda.frontend.form;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.univalle.tienda.frontend.dto.ClienteDto;

/** Formulario de registro/edicion de clientes (se envia como JSON al gateway). */
public class ClienteForm {
    private Long id;
    private String nombre;
    private String apellido;
    private String documento;
    private String email;
    private String telefono;
    private String direccion;
    private Long usuarioId;

    public static ClienteForm desde(ClienteDto c) {
        ClienteForm f = new ClienteForm();
        f.id = c.id;
        f.nombre = c.nombre;
        f.apellido = c.apellido;
        f.documento = c.documento;
        f.email = c.email;
        f.telefono = c.telefono;
        f.direccion = c.direccion;
        f.usuarioId = c.usuarioId;
        return f;
    }

    @JsonIgnore
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }
    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
}
