package com.univalle.tienda.usuarios.service;

import com.univalle.tienda.usuarios.dto.UsuarioRequest;
import com.univalle.tienda.usuarios.dto.UsuarioResponse;
import com.univalle.tienda.usuarios.entity.Usuario;
import com.univalle.tienda.usuarios.exception.ConflictoException;
import com.univalle.tienda.usuarios.exception.RecursoNoEncontradoException;
import com.univalle.tienda.usuarios.exception.SolicitudInvalidaException;
import com.univalle.tienda.usuarios.mapper.UsuarioMapper;
import com.univalle.tienda.usuarios.repository.UsuarioRepository;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioMapper mapper;

    public UsuarioServiceImpl(UsuarioRepository repository, PasswordEncoder passwordEncoder, UsuarioMapper mapper) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return repository.findAll(Sort.by("id")).stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse obtener(Long id) {
        return mapper.toResponse(buscar(id));
    }

    @Override
    @Transactional
    public UsuarioResponse crear(UsuarioRequest request) {
        String username = request.username().trim();
        if (repository.existsByUsername(username)) {
            throw new ConflictoException("El usuario '" + username + "' ya existe");
        }
        validarPassword(request.password(), true);
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setPasswordHash(passwordEncoder.encode(request.password()));
        u.setRol(request.rol());
        u.setActivo(request.activo() == null || request.activo());
        return mapper.toResponse(repository.save(u));
    }

    @Override
    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioRequest request) {
        Usuario u = buscar(id);
        String username = request.username().trim();
        if (repository.existsByUsernameAndIdNot(username, id)) {
            throw new ConflictoException("El usuario '" + username + "' ya existe");
        }
        u.setUsername(username);
        u.setRol(request.rol());
        if (request.activo() != null) {
            u.setActivo(request.activo());
        }
        if (request.password() != null && !request.password().isBlank()) {
            validarPassword(request.password(), false);
            u.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        return mapper.toResponse(repository.save(u));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Usuario u = buscar(id);
        // La FK cliente.usuario_id tiene ON DELETE SET NULL: los clientes quedan sin vendedor asignado.
        u.getClientes().forEach(c -> c.setUsuario(null));
        repository.delete(u);
    }

    private Usuario buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario con id " + id + " no existe"));
    }

    private void validarPassword(String password, boolean obligatoria) {
        if (password == null || password.isBlank()) {
            if (obligatoria) {
                throw new SolicitudInvalidaException("password: La contraseña es obligatoria");
            }
            return;
        }
        if (password.length() < 6) {
            throw new SolicitudInvalidaException("password: La contraseña debe tener al menos 6 caracteres");
        }
    }
}
