package com.univalle.tienda.pedidos.client;

import com.univalle.tienda.pedidos.client.dto.ClienteRemoto;
import com.univalle.tienda.pedidos.exception.ServicioNoDisponibleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.util.List;

/** Cliente REST hacia usuarios-service (URL en la variable USUARIOS_URL). */
@Component
public class UsuariosClient {

    private static final String SERVICIO = "usuarios-service";

    private final RestClient restClient;
    private final ErrorRemotoTraductor traductor;

    public UsuariosClient(RestClient.Builder builder, ErrorRemotoTraductor traductor,
                          @Value("${servicios.usuarios-url}") String baseUrl) {
        this.restClient = builder.clone().baseUrl(baseUrl).build();
        this.traductor = traductor;
    }

    public ClienteRemoto obtenerCliente(Long id) {
        try {
            return restClient.get().uri("/api/clientes/{id}", id)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, res) -> {
                        throw traductor.traducir(SERVICIO, res);
                    })
                    .body(ClienteRemoto.class);
        } catch (ResourceAccessException e) {
            throw new ServicioNoDisponibleException("No fue posible comunicarse con " + SERVICIO, e);
        }
    }

    public List<ClienteRemoto> listarClientes() {
        try {
            return restClient.get().uri("/api/clientes")
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, res) -> {
                        throw traductor.traducir(SERVICIO, res);
                    })
                    .body(new ParameterizedTypeReference<List<ClienteRemoto>>() { });
        } catch (ResourceAccessException e) {
            throw new ServicioNoDisponibleException("No fue posible comunicarse con " + SERVICIO, e);
        }
    }
}
