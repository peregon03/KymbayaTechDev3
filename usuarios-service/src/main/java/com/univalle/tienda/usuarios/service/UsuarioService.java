package com.univalle.tienda.usuarios.service;

import com.univalle.tienda.usuarios.dto.UsuarioRequest;
import com.univalle.tienda.usuarios.dto.UsuarioResponse;

import java.util.List;

public interface UsuarioService {

    List<UsuarioResponse> listar();

    UsuarioResponse obtener(Long id);

    UsuarioResponse crear(UsuarioRequest request);

    UsuarioResponse actualizar(Long id, UsuarioRequest request);

    void eliminar(Long id);
}
