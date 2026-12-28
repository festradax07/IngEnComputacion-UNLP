package usuarios.rest;

import java.net.URI;
import java.util.List;
import java.util.Map;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import jakarta.ws.rs.core.UriInfo;
import usuarios.dao.UsuarioDAO;
import usuarios.modelo.Perfil;
import usuarios.modelo.Usuario;

/**
 * P6 - Recurso REST de usuarios.
 *
 *   GET    /api/usuarios            listado (filtros opcionales ?perfil=&habilitado=)  200
 *   GET    /api/usuarios/{id}       consulta de uno                                    200 | 404
 *   POST   /api/usuarios            alta  (JSON en el body)        201 + Location      | 400 | 409
 *   PUT    /api/usuarios/{id}       modificación completa                              200 | 400 | 404
 *   DELETE /api/usuarios/{id}       baja                                               204 | 404
 *   PATCH  /api/usuarios/{id}       modificación parcial: {"habilitado": true}  (P8)   200 | 404
 *
 * Por defecto cada pedido crea una instancia nueva del recurso (request scope): no guarda estado.
 */
@Path("/usuarios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UsuarioResource {

    @Inject                    // lo provee HK2 según el binder de AppConfig
    private UsuarioDAO dao;

    @Context                   // información de la URI del pedido (para armar el Location)
    private UriInfo uriInfo;

    @GET
    public List<Usuario> listar(@QueryParam("perfil") Perfil perfil,
                                @QueryParam("habilitado") Boolean habilitado) {
        // Devolver el objeto directo = 200 OK; Jackson lo convierte en un arreglo JSON
        return dao.listar().stream()
                .filter(u -> perfil == null || u.getPerfil() == perfil)
                .filter(u -> habilitado == null || u.isHabilitado() == habilitado)
                .toList();
    }

    @GET
    @Path("/{id}")
    public Response obtener(@PathParam("id") Long id) {
        return dao.buscar(id)
                .map(u -> Response.ok(u).build())
                .orElseGet(() -> error(Status.NOT_FOUND, "No existe el usuario " + id));
    }

    @POST
    public Response crear(Usuario usuario) {
        String invalido = validar(usuario);
        if (invalido != null) return error(Status.BAD_REQUEST, invalido);
        if (dao.buscarPorDni(usuario.getDni()).isPresent()) {
            return error(Status.CONFLICT, "Ya existe un usuario con DNI " + usuario.getDni());
        }
        usuario.setHabilitado(false);   // un usuario nuevo espera la habilitación del administrador
        Usuario creado = dao.crear(usuario);

        // 201 Created + header Location con la URI del recurso nuevo: /api/usuarios/{id}
        URI uri = uriInfo.getAbsolutePathBuilder().path(String.valueOf(creado.getId())).build();
        return Response.created(uri).entity(creado).build();
    }

    @PUT
    @Path("/{id}")
    public Response actualizar(@PathParam("id") Long id, Usuario usuario) {
        String invalido = validar(usuario);
        if (invalido != null) return error(Status.BAD_REQUEST, invalido);
        boolean dniDeOtro = dao.buscarPorDni(usuario.getDni()).filter(u -> !u.getId().equals(id)).isPresent();
        if (dniDeOtro) return error(Status.CONFLICT, "Ya existe otro usuario con DNI " + usuario.getDni());

        return dao.actualizar(id, usuario)
                .map(u -> Response.ok(u).build())
                .orElseGet(() -> error(Status.NOT_FOUND, "No existe el usuario " + id));
    }

    @DELETE
    @Path("/{id}")
    public Response borrar(@PathParam("id") Long id) {
        return dao.borrar(id)
                ? Response.noContent().build()                         // 204: OK, sin body
                : error(Status.NOT_FOUND, "No existe el usuario " + id);
    }

    /** Habilitación / inhabilitación (P8): modificación PARCIAL, por eso PATCH y no PUT. */
    @PATCH
    @Path("/{id}")
    public Response cambiarHabilitacion(@PathParam("id") Long id, Map<String, Boolean> cambios) {
        Boolean habilitado = cambios == null ? null : cambios.get("habilitado");
        if (habilitado == null) return error(Status.BAD_REQUEST, "Se espera {\"habilitado\": true|false}");
        return dao.buscar(id)
                .map(u -> { u.setHabilitado(habilitado); return Response.ok(u).build(); })
                .orElseGet(() -> error(Status.NOT_FOUND, "No existe el usuario " + id));
    }

    // ---------------------------------------------------------------------------------------

    private static String validar(Usuario u) {
        if (u == null) return "Falta el usuario en el cuerpo de la petición";
        if (vacio(u.getDni()) || !u.getDni().matches("\\d{7,8}")) return "DNI inválido (7 u 8 dígitos)";
        if (vacio(u.getApellido()) || vacio(u.getNombres())) return "Apellido y nombres son obligatorios";
        if (vacio(u.getEmail()) || !u.getEmail().contains("@")) return "Email inválido";
        return null;
    }

    private static boolean vacio(String s) {
        return s == null || s.isBlank();
    }

    /** Errores también en JSON, para que el cliente (Angular) los pueda mostrar. */
    private static Response error(Status status, String mensaje) {
        return Response.status(status).entity(Map.of("error", mensaje)).build();
    }
}
