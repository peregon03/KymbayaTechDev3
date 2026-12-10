package com.univalle.tienda.usuarios.service;

import com.univalle.tienda.usuarios.dto.ClienteRequest;
import com.univalle.tienda.usuarios.dto.ClienteResponse;
import com.univalle.tienda.usuarios.entity.Cliente;
import com.univalle.tienda.usuarios.entity.Usuario;
import com.univalle.tienda.usuarios.exception.ConflictoException;
import com.univalle.tienda.usuarios.exception.RecursoNoEncontradoException;
import com.univalle.tienda.usuarios.mapper.ClienteMapper;
import com.univalle.tienda.usuarios.repository.ClienteRepository;
import com.univalle.tienda.usuarios.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteServiceImpl implements ClienteService {

    private static final Logger log = LoggerFactory.getLogger(ClienteServiceImpl.class);

    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final ClienteMapper mapper;

    public ClienteServiceImpl(ClienteRepository clienteRepository, UsuarioRepository usuarioRepository,
                              ClienteMapper mapper) {
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return clienteRepository.findAllByOrderByIdAsc().stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponse> buscar(String q) {
        if (q == null || q.isBlank()) {
            return listar();
        }
        return clienteRepository.buscar(q.trim()).stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponse obtener(Long id) {
        return mapper.toResponse(buscarEntidad(id));
    }

    @Override
    @Transactional
    public ClienteResponse crear(ClienteRequest request) {
        if (clienteRepository.existsByDocumento(request.documento().trim())) {
            throw new ConflictoException("Ya existe un cliente con el documento " + request.documento());
        }
        if (clienteRepository.existsByEmail(request.email().trim().toLowerCase())) {
            throw new ConflictoException("Ya existe un cliente con el email " + request.email());
        }
        Cliente c = new Cliente();
        mapper.copiar(request, c);
        c.setUsuario(resolverUsuario(request.usuarioId()));
        Cliente guardado = clienteRepository.save(c);
        log.info("Cliente creado id={}", guardado.getId());
        return mapper.toResponse(guardado);
    }

    @Override
    @Transactional
    public ClienteResponse actualizar(Long id, ClienteRequest request) {
        Cliente c = buscarEntidad(id);
        if (clienteRepository.existsByDocumentoAndIdNot(request.documento().trim(), id)) {
            throw new ConflictoException("Ya existe otro cliente con el documento " + request.documento());
        }
        if (clienteRepository.existsByEmailAndIdNot(request.email().trim().toLowerCase(), id)) {
            throw new ConflictoException("Ya existe otro cliente con el email " + request.email());
        }
        mapper.copiar(request, c);
        c.setUsuario(resolverUsuario(request.usuarioId()));
        return mapper.toResponse(clienteRepository.save(c));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Cliente c = buscarEntidad(id);
        try {
            clienteRepository.delete(c);
            clienteRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictoException("No se puede eliminar el cliente " + id + " porque tiene pedidos registrados");
        }
        log.info("Cliente eliminado id={}", id);
    }

    private Cliente buscarEntidad(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente con id " + id + " no existe"));
    }

    private Usuario resolverUsuario(Long usuarioId) {
        if (usuarioId == null) {
            return null;
        }
        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario con id " + usuarioId + " no existe"));
    }
}
