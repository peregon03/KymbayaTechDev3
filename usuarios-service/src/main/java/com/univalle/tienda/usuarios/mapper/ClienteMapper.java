package com.univalle.tienda.usuarios.mapper;

import com.univalle.tienda.usuarios.dto.ClienteRequest;
import com.univalle.tienda.usuarios.dto.ClienteResponse;
import com.univalle.tienda.usuarios.entity.Cliente;
import com.univalle.tienda.usuarios.entity.Usuario;
import org.springframework.stereotype.Component;

@Component
public class ClienteMapper {

    public ClienteResponse toResponse(Cliente c) {
        Usuario u = c.getUsuario();
        return new ClienteResponse(
                c.getId(),
                c.getNombre(),
                c.getApellido(),
                c.getNombre() + " " + c.getApellido(),
                c.getDocumento(),
                c.getEmail(),
                c.getTelefono(),
                c.getDireccion(),
                u != null ? u.getId() : null,
                u != null ? u.getUsername() : null,
                c.getCreatedAt());
    }

    /** Copia los campos simples del DTO a la entidad (la relacion con usuario la resuelve el servicio). */
    public void copiar(ClienteRequest req, Cliente c) {
        c.setNombre(req.nombre().trim());
        c.setApellido(req.apellido().trim());
        c.setDocumento(req.documento().trim());
        c.setEmail(req.email().trim().toLowerCase());
        c.setTelefono(vacioANull(req.telefono()));
        c.setDireccion(vacioANull(req.direccion()));
    }

    private String vacioANull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
