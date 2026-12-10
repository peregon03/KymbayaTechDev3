package com.univalle.tienda.usuarios.service;

import com.univalle.tienda.usuarios.dto.ClienteRequest;
import com.univalle.tienda.usuarios.dto.ClienteResponse;

import java.util.List;

public interface ClienteService {

    List<ClienteResponse> listar();

    List<ClienteResponse> buscar(String q);

    ClienteResponse obtener(Long id);

    ClienteResponse crear(ClienteRequest request);

    ClienteResponse actualizar(Long id, ClienteRequest request);

    void eliminar(Long id);
}
