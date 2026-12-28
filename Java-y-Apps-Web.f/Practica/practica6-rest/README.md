# Práctica 6 — REST con JAX-RS (Jersey)

**Temas:** principios REST; JAX-RS.

| | |
|---|---|
| Implementación de JAX-RS | **Jersey 3.1** (JAX-RS 3.1, Jakarta EE 10) + **Jackson** (JSON) + **HK2** (inyección de dependencias) |
| Base de la API | `http://localhost:8080/usuarios-rest/api` |
| Pruebas | [probar-api.sh](probar-api.sh) (curl) y [postman_coleccion.json](postman_coleccion.json) (importar en Postman) |

```
practica6-rest/src/main/java/usuarios/
├── modelo/   Usuario (POJO), Perfil (enum: ADMINISTRADOR, PERSONAL_SALUD, REFERENTE_ORGANIZACION)
├── dao/      UsuarioDAO (interface), UsuarioDAOMemoria (implementación en memoria, singleton)
└── rest/     AppConfig      → @ApplicationPath("/api") + binder de HK2   (sin web.xml)
              UsuarioResource → @Path("/usuarios")                          (los servicios)
              CorsFilter      → headers CORS para Angular (P8)
```
> La persistencia es en memoria porque la práctica trata sobre REST. Para usar una BD alcanza con otra implementación de `UsuarioDAO` (JPA, como en la P4) y cambiar **una línea** del binder.

---

## Ejercicio 1 — Diseño del servicio

**a) URI de un usuario particular:** `/usuarios/{id}` → por ejemplo `/usuarios/7`.
Cada usuario es un **recurso** con su propia URI; la colección de todos es `/usuarios`.

**b) Verbos HTTP**

| Verbo | URI | Operación |
|---|---|---|
| `GET` | `/usuarios` | listar todos (admite filtros: `?perfil=PERSONAL_SALUD&habilitado=false`) |
| `GET` | `/usuarios/{id}` | consultar uno |
| `POST` | `/usuarios` | **alta**: crea un recurso nuevo, y la URI la **genera el servidor** |
| `PUT` | `/usuarios/{id}` | **modificación**: reemplaza el recurso en esa URI (idempotente) |
| `DELETE` | `/usuarios/{id}` | **baja** |
| `PATCH` *(extra, P8)* | `/usuarios/{id}` | modificación **parcial**: `{"habilitado": true}` |

Regla de REST: **no cambiar la semántica de los verbos** (❌ `GET /usuarios?accion=borrar&id=7`). Los *query params* se usan para **filtrar**, no para indicar la operación.

**c) Petición para crear un usuario**
```http
POST /usuarios-rest/api/usuarios HTTP/1.1
Host: localhost:8080
Content-Type: application/json          ← formato del cuerpo que se envía
Accept: application/json                ← formato que se espera en la respuesta

{ "dni": "35123456", "apellido": "Estrada", "nombres": "Francisco",
  "domicilio": "Calle 1 N° 100, La Plata", "genero": "Masculino",
  "email": "fran@mail.com", "perfil": "PERSONAL_SALUD" }
```
(Sin `id`: lo asigna el servidor.)

**d) Respuesta al crear y para qué sirve `Location`**
```http
HTTP/1.1 201 Created
Location: http://localhost:8080/usuarios-rest/api/usuarios/4
Content-Type: application/json

{ "id": 4, "dni": "35123456", ..., "habilitado": false }
```
**201 Created** indica que se creó un recurso nuevo. Como en un POST la URI la **inventa el servidor**, el header **`Location`** le dice al cliente **dónde quedó** el recurso creado, para que pueda consultarlo, modificarlo o borrarlo después. Si hay errores: **400** (datos inválidos) o **409 Conflict** (DNI repetido).

**e) Resto de las operaciones**

| Operación | Petición | Respuesta |
|---|---|---|
| **Baja** | `DELETE /usuarios/4` (sin cuerpo) | **204 No Content** (sin cuerpo) · **404** si no existe |
| **Modificación** | `PUT /usuarios/4` + `Content-Type: application/json` + **el usuario completo** | **200 OK** + usuario actualizado · 400 · 404 · 409 |
| **Consulta por id** | `GET /usuarios/4` + `Accept: application/json` | **200 OK** + usuario en JSON · **404** + `{"error": "..."}` |
| **Listado** | `GET /usuarios` | **200 OK** + arreglo JSON (`[]` si no hay ninguno: una lista vacía **no** es 404) |

En ninguna de estas hace falta `Location`: la URI del recurso ya la conoce el cliente (es la que usó).

**Idempotencia:** `GET`, `PUT` y `DELETE` son idempotentes (repetirlos deja el mismo estado). `POST` **no** (cada repetición crea otro usuario).

---

## Ejercicio 2 — Implementación con JAX-RS

### Configuración sin `web.xml` — [AppConfig](src/main/java/usuarios/rest/AppConfig.java)
```java
@ApplicationPath("/api")
public class AppConfig extends ResourceConfig {
    public AppConfig() {
        packages("usuarios.rest");                       // busca @Path y @Provider
        register(new AbstractBinder() {                  // HK2
            protected void configure() {
                bind(UsuarioDAOMemoria.class).to(UsuarioDAO.class).in(Singleton.class);
            }
        });
    }
}
```
**¿Cómo funciona sin `web.xml`?** Jersey incluye un **`ServletContainerInitializer`** (Servlet 3.0). Al arrancar, Tomcat lo invoca (`onStartup`), Jersey encuentra la subclase de `ResourceConfig` y **registra su servlet dispatcher programáticamente** en `/api/*`. Es la "opción 3" de la teoría (las otras: solo `web.xml`, o `web.xml` + `Application`).

**Inyección de dependencias (HK2):** el binder dice *"cuando alguien pida `@Inject UsuarioDAO`, entregale un `UsuarioDAOMemoria`, siempre la misma instancia"*. El recurso depende de la **interfaz**, no de la implementación (principio de inversión de dependencias, la D de SOLID).

### El recurso — [UsuarioResource](src/main/java/usuarios/rest/UsuarioResource.java)
| Anotación | Uso |
|---|---|
| `@Path("/usuarios")`, `@Path("/{id}")` | URI de la clase y de los métodos |
| `@GET @POST @PUT @DELETE @PATCH` | verbo HTTP que atiende cada método |
| `@Produces(APPLICATION_JSON)` / `@Consumes(APPLICATION_JSON)` | formato de la respuesta / del cuerpo aceptado |
| `@PathParam("id")`, `@QueryParam("perfil")` | inyectan partes de la URI en los parámetros |
| `@Inject` | dependencia que provee HK2 |
| `@Context UriInfo` | información de la URI, para armar el `Location` |

- **Devolver el objeto directo** (`List<Usuario>`) = 200 OK; Jackson lo convierte a JSON.
- **Devolver `Response`** permite elegir el código y los headers: `Response.created(uri).entity(u)`, `Response.noContent()`, `Response.status(404).entity(...)`.
- El JSON → `Usuario` del cuerpo del POST/PUT lo hace **Jackson** usando el constructor vacío y los setters.
- Por defecto Jersey crea una **instancia nueva del recurso por cada pedido**. Por eso el estado vive en el DAO singleton, que usa `ConcurrentHashMap` y `AtomicLong` (lo acceden muchos threads a la vez).

### CORS — [CorsFilter](src/main/java/usuarios/rest/CorsFilter.java)
Hace falta para la P8: Angular (`localhost:4200`) y la API (`localhost:8080`) son **orígenes distintos** (cambia el puerto). `PUT`, `PATCH`, `DELETE` y `POST` con `application/json` provocan un **pre-flight** `OPTIONS`. Jersey responde los `OPTIONS` solo, y este `ContainerResponseFilter` (`@Provider`, el filtro de JAX-RS) les agrega `Access-Control-Allow-Origin/Methods/Headers` a todas las respuestas. También expone `Location` para que Angular pueda leerlo.

---

## Ejercicio 3 — Pruebas
`./probar-api.sh http://localhost:8080/usuarios-rest/api` (o importar la colección en Postman). Resultado real:
```
GET    /usuarios                      → 200  [ ...3 usuarios... ]
GET    /usuarios?perfil=PERSONAL_SALUD → 200  [ Gómez ]
GET    /usuarios/1                    → 200  { "id":1, "apellido":"Pérez", ... }
POST   /usuarios                      → 201  Location: .../api/usuarios/4
POST   /usuarios (DNI repetido)       → 409  {"error":"Ya existe un usuario con DNI 35123456"}
POST   /usuarios (DNI "abc")          → 400  {"error":"DNI inválido (7 u 8 dígitos)"}
PUT    /usuarios/4                    → 200  { ..., "nombres":"Francisco J.", ... }
PATCH  /usuarios/4 {"habilitado":true}→ 200  { ..., "habilitado":true }
DELETE /usuarios/4                    → 204
GET    /usuarios/4                    → 404  {"error":"No existe el usuario 4"}
OPTIONS (pre-flight desde :4200)      → 200  Access-Control-Allow-Origin: http://localhost:4200 ...
```

## Para el final
- REST = **estilo arquitectónico** (no un protocolo): recursos con URI, interfaz uniforme (verbos HTTP), sin estado, representaciones (JSON).
- **JAX-RS** es la especificación; **Jersey**, la implementación (como JPA/Hibernate).
- Códigos: 200, **201 + Location**, 204, 400, 404, 409. POST vs PUT; idempotencia.
- `ServletContainerInitializer` → configuración sin XML. HK2 / `@Inject` → DI.
- CORS: *simple request* vs. *pre-flight*; lo hace cumplir el **navegador**, no el servidor (curl y Postman lo ignoran).
