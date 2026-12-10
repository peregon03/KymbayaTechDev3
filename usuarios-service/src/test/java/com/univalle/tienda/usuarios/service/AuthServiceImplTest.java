package com.univalle.tienda.usuarios.service;

import com.univalle.tienda.usuarios.dto.LoginRequest;
import com.univalle.tienda.usuarios.dto.LoginResponse;
import com.univalle.tienda.usuarios.entity.Rol;
import com.univalle.tienda.usuarios.entity.Usuario;
import com.univalle.tienda.usuarios.exception.CredencialesInvalidasException;
import com.univalle.tienda.usuarios.mapper.UsuarioMapper;
import com.univalle.tienda.usuarios.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private AuthServiceImpl service;

    @BeforeEach
    void setUp() {
        JwtService jwt = new JwtService("clave-de-prueba-con-mas-de-32-caracteres-123", 60);
        service = new AuthServiceImpl(usuarioRepository, encoder, jwt, new UsuarioMapper());
    }

    private Usuario usuario(boolean activo) {
        Usuario u = new Usuario();
        u.setId(1L);
        u.setUsername("admin");
        u.setPasswordHash(encoder.encode("admin123"));
        u.setRol(Rol.ADMIN);
        u.setActivo(activo);
        return u;
    }

    @Test
    void loginCorrectoDevuelveToken() {
        when(usuarioRepository.findByUsername("admin")).thenReturn(Optional.of(usuario(true)));

        LoginResponse resp = service.login(new LoginRequest("admin", "admin123"));

        assertThat(resp.token()).isNotBlank();
        assertThat(resp.rol()).isEqualTo("ADMIN");
    }

    @Test
    void loginConContrasenaIncorrectaFalla() {
        when(usuarioRepository.findByUsername("admin")).thenReturn(Optional.of(usuario(true)));

        assertThatThrownBy(() -> service.login(new LoginRequest("admin", "otra")))
                .isInstanceOf(CredencialesInvalidasException.class);
    }

    @Test
    void loginDeUsuarioInactivoFalla() {
        when(usuarioRepository.findByUsername("admin")).thenReturn(Optional.of(usuario(false)));

        assertThatThrownBy(() -> service.login(new LoginRequest("admin", "admin123")))
                .isInstanceOf(CredencialesInvalidasException.class);
    }
}
