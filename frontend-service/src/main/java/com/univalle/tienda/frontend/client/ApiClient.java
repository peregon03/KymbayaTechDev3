package com.univalle.tienda.frontend.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.univalle.tienda.frontend.config.SesionUsuario;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.function.Supplier;

/**
 * Unico punto de acceso al back-end: todas las llamadas van al API Gateway (GATEWAY_URL)
 * con el JWT guardado en la sesion del usuario.
 */
@Component
public class ApiClient {

    private static final Logger log = LoggerFactory.getLogger(ApiClient.class);

    private final RestClient rest;
    private final ObjectMapper objectMapper;

    public ApiClient(RestClient.Builder builder, ObjectMapper objectMapper,
                     @Value("${gateway.url}") String gatewayUrl) {
        this.rest = builder.clone().baseUrl(gatewayUrl).build();
        this.objectMapper = objectMapper;
    }

    public <T> T get(String uri, Class<T> tipo, Object... vars) {
        return ejecutar(() -> rest.get().uri(uri, vars).headers(this::autorizacion)
                .retrieve().onStatus(HttpStatusCode::isError, this::manejarError).body(tipo));
    }

    public <T> T get(String uri, ParameterizedTypeReference<T> tipo, Object... vars) {
        return ejecutar(() -> rest.get().uri(uri, vars).headers(this::autorizacion)
                .retrieve().onStatus(HttpStatusCode::isError, this::manejarError).body(tipo));
    }

    public <T> T post(String uri, Object cuerpo, Class<T> tipo, Object... vars) {
        return ejecutar(() -> rest.post().uri(uri, vars).headers(this::autorizacion)
                .contentType(MediaType.APPLICATION_JSON).body(cuerpo)
                .retrieve().onStatus(HttpStatusCode::isError, this::manejarError).body(tipo));
    }

    public <T> T put(String uri, Object cuerpo, Class<T> tipo, Object... vars) {
        return ejecutar(() -> rest.put().uri(uri, vars).headers(this::autorizacion)
                .contentType(MediaType.APPLICATION_JSON).body(cuerpo)
                .retrieve().onStatus(HttpStatusCode::isError, this::manejarError).body(tipo));
    }

    public <T> T patch(String uri, Object cuerpo, Class<T> tipo, Object... vars) {
        return ejecutar(() -> rest.patch().uri(uri, vars).headers(this::autorizacion)
                .contentType(MediaType.APPLICATION_JSON).body(cuerpo)
                .retrieve().onStatus(HttpStatusCode::isError, this::manejarError).body(tipo));
    }

    public void delete(String uri, Object... vars) {
        ejecutar(() -> rest.delete().uri(uri, vars).headers(this::autorizacion)
                .retrieve().onStatus(HttpStatusCode::isError, this::manejarError).toBodilessEntity());
    }

    // ------------------------------------------------------------------

    private <T> T ejecutar(Supplier<T> llamada) {
        try {
            return llamada.get();
        } catch (ResourceAccessException e) {
            log.error("No se pudo conectar con el API Gateway: {}", e.getMessage());
            throw new ApiException(503, "No fue posible conectar con el API Gateway. Intente de nuevo en unos segundos.");
        }
    }

    private void autorizacion(HttpHeaders headers) {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            HttpSession session = attrs.getRequest().getSession(false);
            if (session != null && session.getAttribute(SesionUsuario.TOKEN) instanceof String token) {
                headers.setBearerAuth(token);
            }
        }
    }

    private void manejarError(HttpRequest request, ClientHttpResponse response) throws IOException {
        int status = response.getStatusCode().value();
        String mensaje = leerMensaje(response);
        if (status == 401 && !request.getURI().getPath().startsWith("/api/auth/")) {
            throw new SesionExpiradaException();
        }
        throw new ApiException(status, mensaje);
    }

    private String leerMensaje(ClientHttpResponse response) {
        try {
            String cuerpo = new String(response.getBody().readAllBytes(), StandardCharsets.UTF_8);
            JsonNode nodo = objectMapper.readTree(cuerpo);
            if (nodo != null && nodo.hasNonNull("message")) {
                return nodo.get("message").asText();
            }
        } catch (Exception ignored) {
            // cuerpo vacio o no JSON
        }
        return "Error al procesar la solicitud";
    }
}
