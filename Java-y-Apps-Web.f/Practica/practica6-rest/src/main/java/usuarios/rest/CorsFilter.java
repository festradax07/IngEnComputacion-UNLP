package usuarios.rest;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.ext.Provider;

/**
 * CORS (necesario para la P8): Angular corre en http://localhost:4200 y la API en
 * http://localhost:8080 -> distinto ORIGEN (cambia el puerto), y el navegador bloquea la
 * respuesta salvo que el servidor la autorice con los headers Access-Control-*.
 *
 * PUT, DELETE, PATCH y POST con Content-Type application/json generan un pedido "pre-flight"
 * (OPTIONS) antes del pedido real. Jersey responde OPTIONS automáticamente y este filtro,
 * que se ejecuta en TODAS las respuestas, le agrega los headers.
 *
 * Es un filtro de JAX-RS (no un servlet Filter): misma idea, otra API.
 */
@Provider
public class CorsFilter implements ContainerResponseFilter {

    @Override
    public void filter(ContainerRequestContext req, ContainerResponseContext res) {
        MultivaluedMap<String, Object> h = res.getHeaders();
        h.putSingle("Access-Control-Allow-Origin", "http://localhost:4200");
        h.putSingle("Access-Control-Allow-Methods", "GET, POST, PUT, PATCH, DELETE, OPTIONS");
        h.putSingle("Access-Control-Allow-Headers", "origin, content-type, accept, authorization");
        h.putSingle("Access-Control-Expose-Headers", "Location");   // para que Angular pueda leerlo
        h.putSingle("Access-Control-Max-Age", "86400");             // cachea el pre-flight 1 día
    }
}
