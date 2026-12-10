package com.univalle.tienda.gateway.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;

class JwtAuthenticationFilterTest {

    private static final String SECRETO = "clave-de-prueba-con-mas-de-32-caracteres-123";

    private final JwtAuthenticationFilter filtro =
            new JwtAuthenticationFilter(new JwtValidator(SECRETO), new ObjectMapper());

    private String token(String rol) {
        return Jwts.builder().subject("usuario").claim("rol", rol)
                .expiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(Keys.hmacShaKeyFor(SECRETO.getBytes(StandardCharsets.UTF_8)))
                .compact();
    }

    private boolean ejecutar(MockServerWebExchange exchange) {
        AtomicBoolean continuo = new AtomicBoolean(false);
        GatewayFilterChain cadena = ex -> {
            continuo.set(true);
            return Mono.empty();
        };
        filtro.filter(exchange, cadena).block();
        return continuo.get();
    }

    @Test
    void sinTokenResponde401() {
        MockServerWebExchange ex = MockServerWebExchange.from(MockServerHttpRequest.get("/api/productos"));
        assertThat(ejecutar(ex)).isFalse();
        assertThat(ex.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void tokenInvalidoResponde401() {
        MockServerWebExchange ex = MockServerWebExchange.from(MockServerHttpRequest.get("/api/productos")
                .header(HttpHeaders.AUTHORIZATION, "Bearer abc.def.ghi"));
        assertThat(ejecutar(ex)).isFalse();
        assertThat(ex.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void tokenValidoDejaPasar() {
        MockServerWebExchange ex = MockServerWebExchange.from(MockServerHttpRequest.get("/api/productos")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token("VENDEDOR")));
        assertThat(ejecutar(ex)).isTrue();
    }

    @Test
    void loginEsPublico() {
        MockServerWebExchange ex = MockServerWebExchange.from(MockServerHttpRequest.post("/api/auth/login"));
        assertThat(ejecutar(ex)).isTrue();
    }

    @Test
    void usuariosSoloParaAdmin() {
        MockServerWebExchange vendedor = MockServerWebExchange.from(MockServerHttpRequest.get("/api/usuarios")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token("VENDEDOR")));
        assertThat(ejecutar(vendedor)).isFalse();
        assertThat(vendedor.getResponse().getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);

        MockServerWebExchange admin = MockServerWebExchange.from(MockServerHttpRequest.get("/api/usuarios")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token("ADMIN")));
        assertThat(ejecutar(admin)).isTrue();
    }
}
