package com.univalle.tienda.gateway.security;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Filtro global del API Gateway:
 * - deja pasar /api/auth/** (login y registro),
 * - exige "Authorization: Bearer &lt;token&gt;" valido en el resto (401 si falta o es invalido),
 * - /api/usuarios/** solo para rol ADMIN (403),
 * - reenvia el usuario y el rol a los microservicios en las cabeceras X-Usuario y X-Rol.
 */
@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private static final List<String> RUTAS_PUBLICAS = List.of("/api/auth/", "/actuator");
    private static final List<String> RUTAS_SOLO_ADMIN = List.of("/api/usuarios");

    private final JwtValidator jwtValidator;
    private final ObjectMapper objectMapper;

    public JwtAuthenticationFilter(JwtValidator jwtValidator, ObjectMapper objectMapper) {
        this.jwtValidator = jwtValidator;
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        if (HttpMethod.OPTIONS.equals(request.getMethod()) || RUTAS_PUBLICAS.stream().anyMatch(path::startsWith)) {
            return chain.filter(exchange);
        }

        String header = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith("Bearer ")) {
            return error(exchange, HttpStatus.UNAUTHORIZED, "Falta el token de autenticacion (Authorization: Bearer <token>)");
        }

        Claims claims;
        try {
            claims = jwtValidator.validar(header.substring(7).trim());
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("Token rechazado en {}: {}", path, e.getMessage());
            return error(exchange, HttpStatus.UNAUTHORIZED, "Token invalido o expirado");
        }

        String usuario = claims.getSubject();
        String rol = claims.get("rol", String.class);
        if (RUTAS_SOLO_ADMIN.stream().anyMatch(path::startsWith) && !"ADMIN".equals(rol)) {
            return error(exchange, HttpStatus.FORBIDDEN, "Solo los administradores pueden gestionar usuarios");
        }

        ServerHttpRequest conUsuario = request.mutate()
                .header("X-Usuario", usuario)
                .header("X-Rol", rol == null ? "" : rol)
                .build();
        return chain.filter(exchange.mutate().request(conUsuario).build());
    }

    @Override
    public int getOrder() {
        return -1;
    }

    private Mono<Void> error(ServerWebExchange exchange, HttpStatus status, String mensaje) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("timestamp", LocalDateTime.now().toString());
        cuerpo.put("status", status.value());
        cuerpo.put("error", status.getReasonPhrase());
        cuerpo.put("message", mensaje);
        cuerpo.put("path", exchange.getRequest().getURI().getPath());

        byte[] bytes;
        try {
            bytes = objectMapper.writeValueAsBytes(cuerpo);
        } catch (JsonProcessingException e) {
            bytes = ("{\"status\":" + status.value() + "}").getBytes(StandardCharsets.UTF_8);
        }
        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }
}
