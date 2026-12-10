package com.univalle.tienda.pedidos.client;

import com.univalle.tienda.pedidos.client.dto.DescontarRemotoRequest;
import com.univalle.tienda.pedidos.client.dto.MovimientoRemotoRequest;
import com.univalle.tienda.pedidos.client.dto.ProductoRemoto;
import com.univalle.tienda.pedidos.exception.ServicioNoDisponibleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.util.List;

/** Cliente REST hacia inventario-service (URL en la variable INVENTARIO_URL). */
@Component
public class InventarioClient {

    private static final String SERVICIO = "inventario-service";

    private final RestClient restClient;
    private final ErrorRemotoTraductor traductor;

    public InventarioClient(RestClient.Builder builder, ErrorRemotoTraductor traductor,
                            @Value("${servicios.inventario-url}") String baseUrl) {
        this.restClient = builder.clone().baseUrl(baseUrl).build();
        this.traductor = traductor;
    }

    public ProductoRemoto obtenerProducto(Long id) {
        try {
            return restClient.get().uri("/api/productos/{id}", id)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, res) -> {
                        throw traductor.traducir(SERVICIO, res);
                    })
                    .body(ProductoRemoto.class);
        } catch (ResourceAccessException e) {
            throw new ServicioNoDisponibleException("No fue posible comunicarse con " + SERVICIO, e);
        }
    }

    public List<ProductoRemoto> listarProductos() {
        try {
            return restClient.get().uri("/api/productos")
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, res) -> {
                        throw traductor.traducir(SERVICIO, res);
                    })
                    .body(new ParameterizedTypeReference<List<ProductoRemoto>>() { });
        } catch (ResourceAccessException e) {
            throw new ServicioNoDisponibleException("No fue posible comunicarse con " + SERVICIO, e);
        }
    }

    /** Descuenta stock (registra una SALIDA). inventario-service responde 409 si no alcanza. */
    public void descontar(Long productoId, int cantidad, String motivo) {
        enviar("/api/inventario/descontar", new DescontarRemotoRequest(productoId, cantidad, motivo));
    }

    /** Devuelve stock registrando una ENTRADA (cancelacion o eliminacion de pedidos). */
    public void devolver(Long productoId, int cantidad, String motivo) {
        enviar("/api/inventario/movimientos", new MovimientoRemotoRequest(productoId, "ENTRADA", cantidad, motivo));
    }

    private void enviar(String uri, Object cuerpo) {
        try {
            restClient.post().uri(uri)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(cuerpo)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, res) -> {
                        throw traductor.traducir(SERVICIO, res);
                    })
                    .toBodilessEntity();
        } catch (ResourceAccessException e) {
            throw new ServicioNoDisponibleException("No fue posible comunicarse con " + SERVICIO, e);
        }
    }
}
