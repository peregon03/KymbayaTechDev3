package com.univalle.tienda.pedidos.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.univalle.tienda.pedidos.exception.ConflictoException;
import com.univalle.tienda.pedidos.exception.RecursoNoEncontradoException;
import com.univalle.tienda.pedidos.exception.ServicioNoDisponibleException;
import com.univalle.tienda.pedidos.exception.SolicitudInvalidaException;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Convierte las respuestas de error ({timestamp, status, error, message, path})
 * de los otros microservicios en excepciones locales con el mismo significado.
 */
@Component
public class ErrorRemotoTraductor {

    private final ObjectMapper objectMapper;

    public ErrorRemotoTraductor(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public RuntimeException traducir(String servicio, ClientHttpResponse response) throws IOException {
        int status = response.getStatusCode().value();
        String mensaje = leerMensaje(response);
        return switch (status) {
            case 400 -> new SolicitudInvalidaException(mensaje);
            case 404 -> new RecursoNoEncontradoException(mensaje);
            case 409 -> new ConflictoException(mensaje);
            default -> new ServicioNoDisponibleException(
                    servicio + " respondio con estado " + status + ": " + mensaje, null);
        };
    }

    private String leerMensaje(ClientHttpResponse response) {
        try {
            String cuerpo = new String(response.getBody().readAllBytes(), StandardCharsets.UTF_8);
            JsonNode nodo = objectMapper.readTree(cuerpo);
            if (nodo != null && nodo.hasNonNull("message")) {
                return nodo.get("message").asText();
            }
            return cuerpo;
        } catch (Exception e) {
            return "sin detalle";
        }
    }
}
