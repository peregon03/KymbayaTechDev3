package com.univalle.tienda.usuarios.service;

import com.univalle.tienda.usuarios.dto.ClienteRequest;
import com.univalle.tienda.usuarios.dto.ClienteResponse;
import com.univalle.tienda.usuarios.entity.Cliente;
import com.univalle.tienda.usuarios.exception.ConflictoException;
import com.univalle.tienda.usuarios.exception.RecursoNoEncontradoException;
import com.univalle.tienda.usuarios.mapper.ClienteMapper;
import com.univalle.tienda.usuarios.repository.ClienteRepository;
import com.univalle.tienda.usuarios.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClienteServiceImplTest {

    @Mock
    private ClienteRepository clienteRepository;
    @Mock
    private UsuarioRepository usuarioRepository;

    private ClienteServiceImpl service;

    private final ClienteRequest request = new ClienteRequest("Ana", "Pérez", "123456789",
            "Ana@Correo.com", "3001234567", "Calle 1", null);

    @BeforeEach
    void setUp() {
        service = new ClienteServiceImpl(clienteRepository, usuarioRepository, new ClienteMapper());
    }

    @Test
    void crearConDocumentoDuplicadoLanzaConflicto() {
        when(clienteRepository.existsByDocumento("123456789")).thenReturn(true);

        assertThatThrownBy(() -> service.crear(request))
                .isInstanceOf(ConflictoException.class)
                .hasMessageContaining("documento");
        verify(clienteRepository, never()).save(any());
    }

    @Test
    void crearNormalizaEmailYDevuelveNombreCompleto() {
        when(clienteRepository.existsByDocumento(any())).thenReturn(false);
        when(clienteRepository.existsByEmail(any())).thenReturn(false);
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(inv -> {
            Cliente c = inv.getArgument(0);
            c.setId(10L);
            return c;
        });

        ClienteResponse resp = service.crear(request);

        assertThat(resp.id()).isEqualTo(10L);
        assertThat(resp.email()).isEqualTo("ana@correo.com");
        assertThat(resp.nombreCompleto()).isEqualTo("Ana Pérez");
        assertThat(resp.usuarioId()).isNull();
    }

    @Test
    void obtenerInexistenteLanzaNoEncontrado() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtener(99L)).isInstanceOf(RecursoNoEncontradoException.class);
    }
}
