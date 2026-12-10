package com.univalle.tienda.usuarios.service;

import com.univalle.tienda.usuarios.dto.LoginRequest;
import com.univalle.tienda.usuarios.dto.LoginResponse;
import com.univalle.tienda.usuarios.dto.RegisterRequest;
import com.univalle.tienda.usuarios.dto.UsuarioResponse;
import com.univalle.tienda.usuarios.entity.Rol;
import com.univalle.tienda.usuarios.entity.Usuario;
import com.univalle.tienda.usuarios.exception.ConflictoException;
import com.univalle.tienda.usuarios.exception.CredencialesInvalidasException;
import com.univalle.tienda.usuarios.mapper.UsuarioMapper;
import com.univalle.tienda.usuarios.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UsuarioMapper mapper;

    public AuthServiceImpl(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                           JwtService jwtService, UsuarioMapper mapper) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByUsername(request.username().trim())
                .filter(Usuario::isActivo)
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(() -> new CredencialesInvalidasException("Usuario o contraseña incorrectos"));
        log.info("Inicio de sesion correcto: {}", usuario.getUsername());
        String token = jwtService.generarToken(usuario.getUsername(), usuario.getRol().name());
        return new LoginResponse(token, usuario.getUsername(), usuario.getRol().name());
    }

    @Override
    @Transactional
    public UsuarioResponse registrar(RegisterRequest request) {
        String username = request.username().trim();
        if (usuarioRepository.existsByUsername(username)) {
            throw new ConflictoException("El usuario '" + username + "' ya existe");
        }
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setPasswordHash(passwordEncoder.encode(request.password()));
        u.setRol(Rol.VENDEDOR);
        u.setActivo(true);
        Usuario guardado = usuarioRepository.save(u);
        log.info("Usuario registrado: {}", guardado.getUsername());
        return mapper.toResponse(guardado);
    }
}
