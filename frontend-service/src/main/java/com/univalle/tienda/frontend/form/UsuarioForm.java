package com.univalle.tienda.frontend.form;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.univalle.tienda.frontend.dto.UsuarioDto;

public class UsuarioForm {
    private Long id;
    private String username;
    private String password;
    private String rol = "VENDEDOR";
    private boolean activo = true;

    public static UsuarioForm desde(UsuarioDto u) {
        UsuarioForm f = new UsuarioForm();
        f.id = u.id;
        f.username = u.username;
        f.rol = u.rol;
        f.activo = u.activo;
        return f;
    }

    @JsonIgnore
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
