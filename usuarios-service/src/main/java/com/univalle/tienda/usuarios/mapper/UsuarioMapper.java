package com.univalle.tienda.usuarios.mapper;

import com.univalle.tienda.usuarios.dto.UsuarioResponse;
import com.univalle.tienda.usuarios.entity.Usuario;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {

    public UsuarioResponse toResponse(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getUsername(), u.getRol().name(), u.isActivo(), u.getCreatedAt());
    }
}
