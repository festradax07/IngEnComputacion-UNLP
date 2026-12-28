# Java y Aplicaciones Avanzadas sobre Internet — Resumen para el final

> Basado en las teorías de la cursada 2025 (Queiruga / Rosso). El final es **escrito** (para quienes aprobaron cursada sin promocionar).
> Lo marcado con ⚠️ no tiene diapositiva propia en el material (JWT, Docker): está en el programa, así que conviene saberlo igual.

---

## 0. La foto completa (lo que hay que poder explicar de memoria)

```
 Navegador (Client tier)                 Servidor Jakarta EE (Middle tier)                 Data tier
┌──────────────────────┐   HTTP+JSON   ┌───────────────────────────────────────────┐   JDBC   ┌──────┐
│ Angular (SPA, MVC en │ ────────────▶ │ Filtros (CORS, auth JWT, log)              │ ───────▶ │  BD  │
│ el cliente)          │               │   ↓                                         │          └──────┘
│  Componentes+templ.  │               │ Servlet de Jersey (dispatcher JAX-RS)       │
│  Servicios (HttpCl.) │ ◀──────────── │   ↓                                         │
│  Router, Guards,     │               │ Recursos JAX-RS (@Path, @GET...)            │
│  Interceptors        │               │   ↓ @Inject (CDI / HK2)                     │
└──────────────────────┘               │ Servicios / DAOs                            │
                                       │   ↓                                         │
                                       │ JPA (EntityManager → Hibernate → JDBC)      │
                                       └───────────────────────────────────────────┘
                                         Contenedor Web: Tomcat 10 (Jakarta EE / Servlet 5+)
```

- **Layer** = capa *lógica* (organización del código). **Tier** = capa *física* (dónde se ejecuta). Los layers se despliegan en tiers.
- Arquitectura de la cátedra: **3 tiers**. El MVC está **del lado del navegador** (Angular); el backend expone **servicios REST** (JAX-RS) que persisten con **JPA**.
- Todo el desarrollo Jakarta EE se enfoca en el **middle tier**.

---

## 1. Jakarta EE: plataforma, componentes y contenedores

**Sabores de Java:** JSE (escritorio, base de todo), **JEE/Jakarta EE** (servidor, multiusuario, distribuido), JME (móviles, no prosperó; Android ganó).

**Jakarta EE**
- Desde JEE 9 lo lidera la **Eclipse Foundation** (antes el **JCP**), por eso cambió de nombre y de paquete: `javax.*` → **`jakarta.*`**.
- **Es un conjunto de especificaciones, NO un producto.** Incluye: documentos de especificación + API, **TCK** (tests de compatibilidad para quien implementa) e **implementación de referencia** (Eclipse **GlassFish**).
- ¿Para qué sirven las especificaciones? Convierten las tecnologías en **estándares**: cada fabricante implementa respetándolas → **portabilidad e independencia del fabricante** ("Write once, run anywhere" del lado servidor).
- **Aplicación empresarial**: implementa la lógica de negocio y cumple requerimientos no funcionales (distribuida, alta disponibilidad, tolerante a fallas, segura, transaccional, concurrente, escalable, interoperable).
- **Plataforma empresarial**: infraestructura que brinda los servicios para ejecutarla.

**Componente**: unidad de software que cumple restricciones de la especificación, se ensambla en una aplicación y **se ejecuta dentro de un contenedor**. Tipos: clientes (web/escritorio), componentes web (Servlets, JSF, JSP), Enterprise Beans (EJB de sesión, entidad, orientados a mensajes).

**Contenedor**: entorno de ejecución **seguro y controlado** que le da servicios implícitos a las componentes (gestión de recursos, seguridad, transacciones, concurrencia) y **gestiona su ciclo de vida**. Tipos: contenedor de aplicación cliente, **contenedor web** (servlets, filtros, listeners, JSP/JSF), contenedor EJB.

**Perfiles**: subconjunto de la plataforma para una clase de aplicaciones. Usamos el **Web Profile**: Servlets, JAX-RS, JPA, JDBC, JSON-P, CDI (JSF/JSP existen pero no los usamos).

**Servidores**: solo contenedor web → **Tomcat**, Jetty. Completos → GlassFish, JBoss/WildFly, Geronimo. Propietarios → WebSphere, WebLogic.

**Descriptores**: `web.xml` (web), `ejb-jar.xml` (EJB), `application-client.xml` (cliente).

---

## 2. Servlets

**Qué es**: componente web Java, **gestionado por el contenedor web**, que genera contenido dinámico siguiendo el modelo **pedido–respuesta**.

**Responsabilidades del contenedor web**: conectividad de red; capturar el request HTTP, traducirlo a objetos (`HttpServletRequest/Response`), dárselo al servlet y armar la respuesta HTTP; gestionar el ciclo de vida; manejar errores; seguridad. Se comunica con el servlet mediante **métodos callback**.

### Ciclo de vida (`jakarta.servlet.Servlet`)
1. **Carga e instanciación** (al arrancar o en el primer pedido; lo decide el contenedor).
2. **`init(ServletConfig)`** — una sola vez; carga recursos. Si lanza excepción, el servlet **no se pone en servicio**.
3. **`service(req, res)`** — por cada pedido.
4. **`destroy()`** — antes de removerlo; libera recursos.

> 🔑 **Una única instancia por servlet declarado (singleton) y multithread**: el contenedor atiende pedidos concurrentes ejecutando `service()` en **varios threads** (pool). **No es thread-safe**: cuidado con variables de instancia/clase y recursos compartidos (usar variables locales o sincronizar).

### Jerarquía de la API
- `jakarta.servlet.Servlet` (interface central) → `GenericServlet` (abstracta, `service()` abstracto, independiente del protocolo) → `jakarta.servlet.http.HttpServlet` (la que se extiende).
- `HttpServlet.service()` mira el método HTTP de la línea de inicio y despacha a **`doGet`, `doPost`, `doPut`, `doDelete`, `doHead`, `doOptions`, `doTrace`**.

### Request / Response
- `HttpServletRequest`: `getParameter(k)` (primer valor), `getParameterValues(k)` (checkbox/select múltiple), `getParameterNames()`, headers, atributos de request, archivos, **`getSession()`**, `getRequestDispatcher()`.
- `HttpServletResponse`: `setContentType("text/html")` (**antes** de escribir), `getWriter()` (texto), `getOutputStream()` (binario), `setHeader`, `sendError`, `sendRedirect`.

```java
@WebServlet("/hola")
public class Hola extends HttpServlet {
  protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
    res.setContentType("text/html");
    PrintWriter out = res.getWriter();
    out.println("<h1>Hola " + req.getParameter("nombre") + "</h1>");
  }
}
```

### Configuración: `web.xml` vs anotaciones
- `web.xml` en **`/WEB-INF/web.xml`**: describe **todo** lo que el contenedor necesita saber. Es **declarativo** → se cambia sin recompilar. Orden fijado por el DTD: `context-param` → `filter` → `filter-mapping` → `listener` → `servlet` → `servlet-mapping`.
- `<servlet>` (nombre + clase) + `<servlet-mapping>` (nombre + `url-pattern`).
- `<init-param>` → parámetros **del servlet**, se leen con `ServletConfig.getInitParameter()`.
- Desde **JEE 5 / Servlet 3.0**: anotaciones `@WebServlet(urlPatterns=..., initParams=@WebInitParam(...))`, `@WebFilter`, `@WebListener`. Reducen el `web.xml`.
- **Si el orden de filtros/listeners importa → usar `web.xml`** (con anotaciones el orden no está especificado).

### Módulo web y WAR
- Estructura: *document root* (público: html, css, js, imágenes) + **`WEB-INF/`** (**no accesible por HTTP**): `web.xml`, `classes/` (servlets, filtros, listeners, clases), `lib/` (.jar), `tags/`, TLDs.
- **WAR** (Web ARchive) = JAR (ZIP) con el módulo web; estándar desde Servlet 2.2. En Tomcat se copia en `webapps/` y se despliega solo.
- **Maven**: gestiona dependencias, compila, testea y empaqueta (`mvn clean` borra `target/`, `compile`, `package` genera el `.war`). Todo se define en `pom.xml`.

---

## 3. Sesiones

**Problema**: HTTP es **sin estado** → el servidor no sabe si dos pedidos son del mismo cliente. La **aplicación** es responsable de mantener la sesión.

**`HttpSession`**: objeto **server-side** con el estado de un cliente. El contenedor le asigna un **SESSION ID** (`JSESSIONID`) que viaja por **cookie** (por defecto) o por **reescritura de URL** (si las cookies están deshabilitadas: `res.encodeURL(url)` / `res.encodeRedirectURL(url)`). Se puede pensar como un hash `ID → (hash nombre → objeto)`.

| Método | Qué hace |
|---|---|
| `req.getSession()` / `getSession(true)` | Devuelve la sesión, **o crea una** si no hay |
| `req.getSession(false)` | Devuelve la sesión o **`null`** (no crea) — típico en logout/filtros de auth |
| `setAttribute(nombre, obj)` / `getAttribute(nombre)` | Guardar / recuperar (con **cast**; `null` si no existe). Solo **objetos**, no primitivos |
| `removeAttribute`, `getAttributeNames` | |
| `invalidate()` | Destruye la sesión (logout) |
| `isNew()` | `true` si el cliente todavía no "se unió" (no devolvió el ID) |
| `setMaxInactiveInterval(seg)` | Timeout programático |

- **Timeout**: el cliente no puede avisar que terminó → toda sesión expira por inactividad. En `web.xml`: `<session-config><session-timeout>30</session-timeout></session-config>` (**minutos**; ≤0 = nunca expira).

**Sesiones en cluster (multi-servidor)** — pregunta clásica:
- **Sticky session**: todos los pedidos de un usuario van al mismo servidor. Simple y performante, pero **mal balanceo** y si el servidor cae **se pierde la sesión**.
- **Session smearing** (preferida): todos los servidores comparten el estado — (a) **réplica en memoria** (requiere `<distributable/>` en `web.xml` y que los atributos de sesión implementen **`Serializable`**) o (b) **persistencia centralizada** en BD/archivos (más lento).

---

## 4. ServletContext, Listeners, forward/redirect

### Los 4 alcances (scopes) — saber compararlos
| Alcance | Objeto | Vive | Compartido por |
|---|---|---|---|
| Página/local | variable local | el método | nadie (thread-safe) |
| **Request** | `HttpServletRequest` | un pedido (incluye forward) | las componentes de ese pedido |
| **Sesión** | `HttpSession` | hasta timeout/invalidate | los pedidos de **un** cliente |
| **Aplicación** | `ServletContext` | mientras la app corre | **todos** los clientes y componentes |

### `ServletContext`
- Representación en ejecución de la aplicación web: **uno por aplicación por JVM** (en cluster, uno por JVM). Asociado al **context root** (ej. `/compras`).
- Se obtiene con `getServletContext()` o `getServletConfig().getServletContext()`.
- Sirve para: **parámetros de inicialización globales** (`<context-param>` → `getInitParameter()`), **recursos estáticos** (`getResource`, `getResourceAsStream("/WEB-INF/x.txt")`, `getRealPath`, `getResourcePaths`), **log** (`log(msg)`, `log(msg, ex)`), **atributos de alcance aplicación** (`setAttribute/getAttribute`), `getRequestDispatcher`.
- ⚠️ Usar el alcance aplicación con moderación: el GC no libera esos objetos hasta que se baja la app. Y es **recurso compartido** → problemas de concurrencia (también `HttpSession`, que puede recibir dos pedidos simultáneos del mismo cliente).
- **`ServletConfig` vs `ServletContext`**: config = parámetros **de un servlet** (`<init-param>`); context = parámetros **de toda la app** (`<context-param>`).

### Listeners (desde Servlet 2.3)
Interfaces que el contenedor **instancia y registra**; notifican eventos del ciclo de vida. Se declaran con `<listener>` o `@WebListener`.

| Listener | Eventos | Uso típico |
|---|---|---|
| **`ServletContextListener`** | `contextInitialized` / `contextDestroyed` | Inicializar recursos compartidos: **pool de conexiones**, cargar catálogo desde BD, crear `EntityManagerFactory`. Los pedidos no se atienden hasta que termina `contextInitialized` |
| `ServletContextAttributeListener` | add/remove/replace atributo de contexto | |
| **`HttpSessionListener`** | `sessionCreated` / `sessionDestroyed` | **Contar usuarios conectados** |
| `HttpSessionAttributeListener` | atributos de sesión | |
| `ServletRequestListener` / `...AttributeListener` (2.4) | ciclo de vida del request | |

- Orden: se invocan en el orden declarado al arrancar y **en orden inverso** al bajar. Al bajar la app se notifican **primero los de sesión** y después los de contexto.

### Redirect vs Forward vs Include — pregunta clásica
| | `res.sendRedirect(url)` | `RequestDispatcher.forward(req,res)` | `RequestDispatcher.include(req,res)` |
|---|---|---|---|
| Dónde ocurre | **Cliente**: responde **302**, el navegador hace un **nuevo pedido** | **Servidor** | **Servidor** |
| URL del navegador | Cambia | No cambia | No cambia |
| Atributos de request | Se pierden | Se conservan | Se conservan |
| Puede ir a otra app/sitio | Sí | No (misma app) | No |
| El original… | termina | **deja de ejecutar**, responde el destino | **sigue**; el incluido escribe pero no puede cambiar status ni headers |

`RequestDispatcher` se obtiene con `ctx.getRequestDispatcher("/ruta")` (absoluta desde el context root), `req.getRequestDispatcher("ruta")` (puede ser relativa) o `ctx.getNamedDispatcher("nombreServlet")`.

---

## 5. Filtros

**Qué es**: componente web que se ubica **entre el pedido y el recurso destino** (dinámico o estático). Normalmente **no genera la respuesta**: pre-procesa el request y/o post-procesa la response. **No depende del recurso** al que se aplica → se compone con cualquiera. Desde Servlet 2.3.

**Para qué**: requerimientos **no funcionales** — autenticación/autorización, logging y auditoría, compresión (GZIP), encriptación, caching, conversión de imágenes, **CORS**, **validar JWT**, detectar SQL injection.

**Ciclo de vida** (`jakarta.servlet.Filter`), igual que un servlet: `init(FilterConfig)` una vez · **`doFilter(req, res, chain)`** por pedido · `destroy()`. **Una instancia por filtro declarado, multithread** → thread-safe.
- `FilterConfig` solo está disponible en `init()` (no hay `getFilterConfig()`): guardarlo en un atributo si se necesita después.

**Cadena de filtros (`FilterChain`)**
```java
public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws ... {
  // PRE-procesamiento
  HttpSession s = ((HttpServletRequest) req).getSession(false);
  if (s == null || s.getAttribute("usuario") == null) {
    ((HttpServletResponse) res).sendRedirect("login.html");
    return;                      // ← NO llamar a chain: corta la cadena
  }
  chain.doFilter(req, res);      // ← pasa al siguiente filtro o al recurso
  // POST-procesamiento (después de que respondió el destino)
}
```
- El contenedor arma la cadena según el **orden de declaración en `web.xml`**: primero los mapeados por **`<url-pattern>`**, después los mapeados por **`<servlet-name>`**, y al final el recurso. La cachea.
- Por defecto los filtros solo se aplican a pedidos del **cliente** (`REQUEST`). Con `<dispatcher>` en el `filter-mapping` se puede aplicar también a `FORWARD`, `INCLUDE`, `ERROR`.

**Wrappers**: para *modificar* el request o la response se los envuelve.
- `HttpServletRequestWrapper`: sobreescribir `getParameter`, `getHeader`… (ej: limpiar parámetros con SQL injection, auditar).
- `HttpServletResponseWrapper`: más difícil; se le pasa al servlet un **stream sustituto** (`CharArrayWriter` vía `getWriter()` sobreescrito) para que el filtro capture lo escrito y lo modifique (ej: agregar contador de visitas, comprimir, ajustar `content-length`).

---

## 6. Persistencia: JDBC, DataSource, DAO y JPA

### JDBC
- API única que **independiza la aplicación del motor de BD**. Define **interfaces**; cada proveedor las implementa en un **driver** que traduce las llamadas JDBC al protocolo de la BD.
- URL: `jdbc:<subprotocolo>:<subnombre>` → `jdbc:mysql://localhost:3306/db`, `jdbc:postgresql://localhost:5432/db`.

**Obtener una conexión**
| `DriverManager` (JDBC 1.0) | `DataSource` (JDBC 2.0) — **preferido** |
|---|---|
| **Clase**; `getConnection(url, usr, pwd)`; la app tiene que conocer URL, usuario, etc. | **Interface** implementada por el proveedor; los datos de conexión se configuran **en el servidor** y son transparentes para la app |
| Una conexión nueva cada vez | Puede dar **pool de conexiones** (y transacciones distribuidas) → eficiente y escalable |
| | Se obtiene por **JNDI**: `(DataSource) new InitialContext().lookup("java:comp/env/jdbc/curso")`. `con.close()` **devuelve la conexión al pool** |

**Sentencias**
- `Statement`: `executeQuery(sql)` → `ResultSet` (SELECT) · `executeUpdate(sql)` → `int` filas (INSERT/UPDATE/DELETE/DDL).
- **`PreparedStatement`**: **precompilada** (mejor performance si se repite) y con parámetros `?` seteados con `setInt/setString(pos, val)` → **evita SQL injection**.
- `CallableStatement`: llamar **stored procedures** (`prepareCall("{call sp(?)}")`).
- `ResultSet`: cursor que arranca **antes de la primera fila**; `while (rs.next())`, `rs.getString("col")` o por índice (desde 1).
- Transacciones: `con.setAutoCommit(false)` … `commit()` / `rollback()` en el `catch`. Errores → `SQLException`.

### Patrón DAO (Data Access Object)
- Encapsula **todo el acceso a datos** detrás de una interface (`UsuarioDAO` con `persistir/actualizar/borrar/recuperar/listar`). La lógica de negocio no sabe si hay JDBC, JPA o archivos.
- Se suele usar con un **DAO genérico** (`GenericDAO<T>` + `GenericDAOHibernateJPA<T>`) y una **Factory** (`FactoryDAO.getUsuarioDAO()`) para cambiar la implementación en un solo lugar.

### ORM y JPA
**ORM**: vincula objetos del modelo con tablas relacionales.
- ✅ Pensar en objetos, CRUD de alto nivel, esquema automático, menos SQL repetitivo, detección de cambios, **portabilidad** entre motores.
- ❌ Menor rendimiento (traduce a SQL), curva de aprendizaje.

**JPA** = **especificación** (no implementación) de persistencia para JSE y JEE (nació con EJB 3.0). **Hibernate** es una implementación (otras: EclipseLink, OpenJPA). Principios: motor **pluggable** (cambiar proveedor sin tocar código) y debe poder correr **fuera de un contenedor** JEE. Tres áreas: la API, el lenguaje **JPQL** y los **metadatos de mapeo** (anotaciones/XML).

**Piezas**
- `persistence.xml` en **`META-INF/`** (en un WAR: `WEB-INF/classes/META-INF/`): define la **unidad de persistencia** (clases, proveedor, URL/usuario de BD, `hibernate.hbm2ddl.auto`, etc.).
- `Persistence.createEntityManagerFactory("unidad")` → **`EntityManagerFactory`** (pesado: **uno por aplicación**, ideal crearlo en un `ServletContextListener` o singleton).
- **`EntityManager`** (liviano, uno por operación/request): `persist`, `find`, `merge`, `remove`, `createQuery`, `getTransaction()`.

```java
EntityManager em = emf.createEntityManager();
EntityTransaction tx = em.getTransaction();
try {
  tx.begin();
  em.persist(usuario);
  tx.commit();
} catch (RuntimeException e) {
  if (tx.isActive()) tx.rollback();
  throw e;
} finally { em.close(); }
```

**Estados de una entidad** — muy preguntable
| Estado | Significado |
|---|---|
| **New / Transient** | Recién creada con `new`, sin identidad persistente, no asociada a la sesión (solo en la JVM) |
| **Managed** | Asociada al `EntityManager` (persistida o leída): **todo cambio se sincroniza solo** con la BD al commit (*dirty checking*) |
| **Detached** | Existe en la BD y en memoria, pero el `EntityManager` se cerró. Para volver: `merge()` |
| **Removed** | Marcada con `remove()`: se borra al commit |

El `EntityManager` es el **contexto de persistencia** = caché que **garantiza identidad** (nunca dos objetos en sesión para la misma fila) y optimiza el SQL.

**Entidades**: POJO con `@Entity`, **`@Id`** obligatorio (`@GeneratedValue` para autogenerar), **constructor sin argumentos**, getters/setters; `Serializable` recomendado. `@Table`, `@Column` opcionales (por defecto todo es persistente; `@Transient` para excluir).

**Relaciones**
- En Java/JPA son **unidireccionales**; en la BD, bidireccionales → definir **navegabilidad**.
- `@OneToOne`, `@ManyToOne`, `@OneToMany`, `@ManyToMany`. Colecciones con **interfaces** (`List`, `Set`, `Collection`, `Map`).
- En una bidireccional hay un **dueño** (configura lo físico: `@JoinColumn`, `@JoinTable`) y el otro lado usa **`mappedBy`**. En `@OneToMany`/`@ManyToOne` el dueño es el lado **Many**. **`@ManyToOne` no acepta `mappedBy`**.
- **Fetch**: **EAGER** por defecto en `*ToOne`; **LAZY** por defecto en `*ToMany`. LAZY → riesgo de `LazyInitializationException` si se accede con el objeto *detached*; EAGER → riesgo de cargar demasiado.
- **Cascade**: `PERSIST`, `MERGE`, `REMOVE`, `REFRESH`, `ALL` (+ `DETACH`). Para relaciones dependientes (padre–hijo). Sacar un hijo de la colección **no lo borra** (hay que hacer `remove`, o `orphanRemoval=true`).

**Herencia** (`@Inheritance(strategy=...)`)
| Estrategia | Tablas | Ventaja | Desventaja |
|---|---|---|---|
| **`SINGLE_TABLE`** (default) | una para toda la jerarquía + `@DiscriminatorColumn` | mejor rendimiento (sin joins) | columnas de subclases deben admitir **null** |
| **`JOINED`** | una por clase, unidas por FK | normalizada, flexible | consultas a subclases requieren **joins** |
| **`TABLE_PER_CLASS`** | una por clase concreta (repite campos) | sirve si no hay polimorfismo | consultas polimórficas: **unions** / varias queries; implementación opcional |

**JPQL**: lenguaje **orientado a objetos**, parecido a SQL, que consulta **entidades y atributos**, no tablas.
```java
TypedQuery<Persona> q = em.createQuery(
  "SELECT p FROM Persona p WHERE p.apellido = :ape", Persona.class);
q.setParameter("ape", "Rios");          // o posicionales ?1
List<Persona> l = q.getResultList();    // varios
Persona p = q.getSingleResult();        // uno: NoResultException / NonUniqueResultException
```
- `@NamedQuery(name="Country.findAll", query="SELECT c FROM Country c")` en la entidad → `em.createNamedQuery(...)`. Centraliza y es más legible.
- `TypedQuery<T>` (subinterface de `Query`) evita casts. Proyecciones: `Object[]` o `SELECT NEW paquete.Clase(...)`.

---

## 7. REST y JAX-RS (backend del proyecto)

**Web Service clásico (SOAP)**: interfaz descripta en **WSDL**, mensajes **SOAP** en XML sobre HTTP. **REST** es un **estilo arquitectónico** (Fielding) que "re-significa" HTTP y simplifica.

**Principios REST**
1. **Cliente–servidor** separados.
2. **Sin estado** (*stateless*): cada request lleva todo lo necesario (por eso JWT en vez de `HttpSession`).
3. **Recursos identificados por URIs** (`/usuarios/5`).
4. **Interfaz uniforme y acotada**: los verbos HTTP con su semántica.
5. Se intercambian **representaciones** (JSON/XML) indicadas por `Content-Type` / `Accept`.

| Operación | Verbo | URI | Respuesta típica |
|---|---|---|---|
| Listar | `GET` | `/productos` | 200 + lista |
| Obtener uno | `GET` | `/productos/31` | 200 / **404** |
| Crear | **`POST`** | `/productos` | **201 Created** + header `Location` con la URI nueva |
| Actualizar | **`PUT`** | `/productos/31` | 200 / 204 / 404 |
| Borrar | `DELETE` | `/productos/31` | 204 / 404 |

- **Idempotencia**: GET, PUT, DELETE son idempotentes (repetirlos deja el mismo estado); **POST no**.
- **No cambiar la semántica de los verbos** (❌ `GET /productos?action=update`). Los query params sí para filtrar: `GET /productos?nombre=A`.
- Otros códigos: 400 Bad Request, 401 Unauthorized (no autenticado), 403 Forbidden (sin permiso), 409 Conflict, 500.
- **Ventajas**: separación front/back (evolucionan por separado si se respeta el **contrato**), múltiples clientes (web, Android, iOS) con la misma API, independencia de tecnología.

**JAX-RS** = especificación Java para REST basada en **anotaciones** que vinculan URIs y verbos con métodos. **Jersey** = implementación de referencia (otras: RESTEasy, Apache CXF, Restlet). Jersey provee un **servlet dispatcher** que recibe los pedidos REST y los rutea a los recursos.

| Anotación | Para qué |
|---|---|
| `@Path("/usuarios")`, `@Path("/{id}")` | ruta de la clase/método |
| `@GET @POST @PUT @DELETE @HEAD @OPTIONS` | verbo |
| `@Produces(MediaType.APPLICATION_JSON)` | tipo de la **respuesta** |
| `@Consumes(MediaType.APPLICATION_JSON)` | tipo del **body** aceptado |
| `@PathParam("id")`, `@QueryParam`, `@HeaderParam`, `@FormParam` | inyectar parámetros |
| `@Context` | inyectar `UriInfo`, `HttpHeaders`, etc. |

```java
@Path("/usuarios")
@Produces(MediaType.APPLICATION_JSON)
public class UsuarioResource {
  @Inject private UsuarioDAO dao;

  @GET
  public List<Usuario> listar() { return dao.recuperarTodos("nombre"); }

  @GET @Path("{id}")
  public Response obtener(@PathParam("id") Long id) {
    Usuario u = dao.recuperar(id);
    return u == null ? Response.status(Response.Status.NOT_FOUND).build()
                     : Response.ok(u).build();
  }

  @POST @Consumes(MediaType.APPLICATION_JSON)
  public Response crear(Usuario u, @Context UriInfo uri) {
    dao.persistir(u);
    return Response.created(uri.getAbsolutePathBuilder().path(u.getId().toString()).build())
                   .entity(u).build();          // 201 + Location
  }

  @DELETE @Path("{id}")
  public Response borrar(@PathParam("id") Long id) {
    if (dao.recuperar(id) == null) return Response.status(404).build();
    dao.borrar(id);
    return Response.noContent().build();         // 204
  }
}
```

**Serialización**: JAXB (Java↔XML, integrado en JAX-RS); usamos **Jackson** (Java↔JSON). Para evitar **bucles infinitos** en relaciones bidireccionales: `@JsonIgnore` (atributo) / `@JsonIgnoreProperties` (clase) (o `@JsonManagedReference/@JsonBackReference`).

**Configurar Jersey**: (1) solo `web.xml` (servlet de Jersey + paquetes a escanear), (2) `web.xml` + clase `Application`/`ResourceConfig`, (3) solo una clase `ResourceConfig` con `@ApplicationPath("/api")`. Las opciones 2 y 3 funcionan gracias a **`ServletContainerInitializer`** (Servlet 3.0): el contenedor llama a `onStartup()` al arrancar, y Jersey ahí registra su servlet **programáticamente** sin XML. Probar con **Postman**.

**Diseño de una API REST**: definir para cada entidad sus operaciones **CRUD** + operaciones complejas que involucren varias entidades; para cada una: **URI + verbo + headers (`Content-Type`) + body** del pedido y de la respuesta (código + body).

### Inyección de dependencias (DI / IoC / CDI / HK2)
- **DI**: patrón en el que a una clase **se le suministran** los objetos que necesita (sus dependencias) en lugar de crearlos ella. Lo hace un **contenedor** que inyecta la implementación del contrato (interface). → bajo acoplamiento, testeable, implementa la **D** de SOLID (*Dependency Inversion*).
- **IoC**: se **delega la creación de objetos a un framework**, que usa **reflection** y metadatos (XML o anotaciones).
- **CDI** (Contexts and Dependency Injection, JSR 346 / Jakarta CDI; DI estándar es JSR 330 `@Inject`): beans gestionados por el contenedor + **contextos (scopes)**:
  - `@ApplicationScoped` (una instancia para toda la app), `@RequestScoped` (una por request), `@SessionScoped` (una por sesión HTTP), **`@Dependent`** (default: vive lo que vive quien lo inyecta).
  - `@PostConstruct` / `@PreDestroy` (callbacks de ciclo de vida); `@Produces` / `@Disposes` (fabricar/liberar dependencias que CDI no puede instanciar solo, ej. `EntityManager`); `@Named` para desambiguar; interceptores.
- **HK2**: el framework de DI que usa **Jersey**. Se registra un `AbstractBinder` (`bind(UsuarioDAOImpl.class).to(UsuarioDAO.class)`) en el `ResourceConfig`, y después `@Inject` en los recursos.

### CORS
- **Same-origin policy**: el navegador bloquea pedidos JS a otro **origen** (esquema + host + **puerto**). Angular en `localhost:4200` y la API en `localhost:8080` → **orígenes distintos**.
- **CORS** (especificación W3C): headers extra para que navegador y servidor acuerden si se permite.
- **Simple request** (GET, HEAD, POST con `Content-Type` `text/plain`, `application/x-www-form-urlencoded` o `multipart/form-data`, sin headers custom): el navegador manda `Origin`; el servidor responde con **`Access-Control-Allow-Origin`** (el origen o `*`). Si falta o no coincide → el navegador **rechaza la respuesta**.
- **Pre-flight** (PUT, DELETE, POST con `application/json`, headers custom como `Authorization`): antes, el navegador manda un **`OPTIONS`** con `Access-Control-Request-Method/Headers`; el servidor contesta `Access-Control-Allow-Origin/Methods/Headers` y `Access-Control-Max-Age` (cachea el pre-flight).
- **No es un mecanismo de seguridad del servidor**: son directivas para el **navegador** (Postman/curl lo ignoran).
- Implementación en Java: responder OPTIONS en cada método · **un filtro** (servlet `Filter` o `ContainerResponseFilter` de JAX-RS) que agregue los headers · el **CORS Filter de Tomcat** configurado en `web.xml` · filtro de terceros.
- Alternativas que **evitan** CORS: **proxy de Angular CLI** (`proxy.conf.json`, redirige `/api` al backend) o servir Angular desde **el mismo servidor** que la API.

### ⚠️ JWT (JSON Web Token, RFC 7519)
- Token **autocontenido y firmado** para autenticación **stateless** (encaja con REST: no hay `HttpSession`).
- Formato `header.payload.signature`, cada parte en **Base64URL**: header (`alg`, `typ`), payload (**claims**: `sub`, `exp`, `iat`, roles…), firma = HMAC/RSA(header+payload, **clave secreta del servidor**).
- El payload **no está encriptado**, solo **firmado**: cualquiera lo lee, nadie lo puede modificar sin invalidar la firma → no poner contraseñas.
- Flujo: `POST /auth/login` con credenciales → el servidor valida y **emite el token** → Angular lo guarda (localStorage) → lo manda en cada pedido con **`Authorization: Bearer <token>`** (vía **interceptor**) → en el backend un **filtro** valida firma y `exp`; si falla, **401**.
- Ventajas: stateless, escala horizontalmente sin replicar sesiones, sirve para varios clientes. Desventaja: difícil **revocar** antes de `exp` (por eso expiraciones cortas).

---

## 8. Angular (frontend)

**SPA (Single Page Application)**: se descarga **una sola página** (HTML+JS+CSS) y luego se actualizan **regiones** de esa página trayendo datos (JSON) según la interacción → experiencia tipo escritorio. El **MVC vive en el cliente**. Otros: React, Ember, AngularJS.

**Angular**: plataforma open source (liderada por Google), sucesor de AngularJS. Apps escritas en **TypeScript** + templates HTML.

**TypeScript**: superconjunto de JavaScript (Microsoft) que agrega **tipos estáticos** (chequeo en compilación), clases, interfaces (que pueden tener **propiedades**), genéricos y **decorators**. Se **transpila** a JavaScript (si hay error de tipos avisa pero igual genera el `.js`). `let` = alcance de bloque, `var` = función/global.

### Bloques de construcción
| Pieza | Qué es | Cómo se declara |
|---|---|---|
| **Componente** | clase TS que controla una porción de pantalla + su **template** | `@Component({selector, template/templateUrl, styleUrls})` |
| **Template** | HTML "angularizado" (bindings, directivas) | |
| **Metadatos** | le dicen a Angular cómo procesar una clase | **decorators** |
| **Servicio** | lógica/datos reutilizables (ej. acceso HTTP), **sin vista** | `@Injectable({providedIn:'root'})` |
| **Directiva** | modifica el DOM | `@Directive` |
| **Módulo** | agrupa componentes/servicios; root = `AppModule` | `@NgModule({declarations, imports, providers, bootstrap})` |
| **Standalone** (moderno) | componentes que no necesitan módulo | `@Component({standalone:true, imports:[...]})` + `bootstrapApplication` |

**Arranque**: `main.ts` hace bootstrap del módulo root (o del componente standalone) → crea `AppComponent` → Angular lo inserta en `<app-root>` de `index.html`.

### Data binding — los 4 tipos
| Tipo | Sintaxis | Dirección |
|---|---|---|
| Interpolación | `{{ alumno.nombre }}` | componente → vista |
| Property binding | `[src]="urlImagen"`, `[disabled]="!valido"` | componente → vista |
| Event binding | `(click)="guardar()"` | vista → componente |
| **Two-way** | `[(ngModel)]="texto"` (requiere `FormsModule`) | ambos ("banana in a box") |

- Sin corchetes se asigna un **string literal**; con `[ ]` se **evalúa la expresión**.
- **Template expressions** (en `{{}}` y `[]`): sin efectos colaterales (no `=`, `++`, `;`), rápidas; permiten **pipes** `|` y `?.`/`!.`. **Template statements** (en `()`): responden eventos y **sí** tienen efectos colaterales.
- Atributo HTML ≠ propiedad del DOM: el atributo **inicializa** la propiedad; la propiedad cambia, el atributo no. Angular bindea **propiedades**.
- **Pipes**: `date`, `uppercase`, `lowercase`, `currency`, `percent`.
- **Variables de referencia** `#var` para referenciar un elemento del DOM o directiva (`#heroForm="ngForm"`).

### Directivas
- **Componentes** (directivas con template).
- **De atributo**: cambian apariencia/comportamiento **sin alterar el layout** (`ngClass`, `ngStyle`, `ngModel`).
- **Estructurales** (con `*`): agregan/quitan elementos del DOM — `*ngIf="cond"`, `*ngFor="let c of cursos; let i = index"`. Desde **Angular 17**: control flow `@if (...) {}` y `@for (item of items; track item.id) {}`.

### Formularios (template-driven)
`FormsModule` + `[(ngModel)]` + `name` en cada control; `#f="ngForm"` sigue valores y validez del formulario; `ngModel` agrega clases CSS de estado (`ng-touched/untouched`, `ng-dirty/pristine`, `ng-valid/invalid`). `(ngSubmit)="onSubmit()"`.

### Routing (`@angular/router`)
```ts
const routes: Routes = [
  { path: '', redirectTo: 'home', pathMatch: 'full' },
  { path: 'home', component: HomeComponent },
  { path: 'productos/:id', component: DetalleComponent,
    children: [{ path: 'specs', component: SpecsComponent }] },
  { path: 'admin', component: AdminComponent, canActivate: [AuthGuard] },
  { path: '**', component: NotFoundComponent }          // siempre al final
];
// RouterModule.forRoot(routes)  ó  provideRouter(routes)
```
- `<base href="/">` en `index.html`. **First-match wins** → rutas específicas arriba, `**` al final.
- `<router-outlet>` = dónde se dibuja el componente de la ruta (puede haber outlets con nombre). `routerLink="/heroes"`, `[routerLink]="['/team', id]"`, `routerLinkActive="active"`. Programático: `router.navigate(['/x', id])`.
- Leer parámetros: `ActivatedRoute` → `route.params.subscribe(p => this.id = +p['id'])` (o `snapshot`). Rutas hijas leen al padre con `route.parent.params`.
- Usa el historial del navegador (botones atrás/adelante funcionan).
- **Guards**: servicio que implementa `CanActivate` (o función `CanActivateFn`); devuelve `true`/`false`/`UrlTree`. Ej: si no está logueado, redirige al login. ⚠️ Protege la **UI**, la seguridad real está en el **backend**.

### Servicios y DI en Angular
- Angular tiene su **propio framework de DI**: un **injector** crea las instancias usando **providers**.
- `@Injectable({ providedIn: 'root' })` → **singleton** para toda la app. Si se lo pone en `providers` de un componente → **una instancia por componente** (compartida con sus hijos).
- Se inyecta por constructor (`constructor(private http: HttpClient)`) o con `inject()` (Angular 14+).
- Buena práctica: **el componente no usa `HttpClient`**; el acceso a datos va encapsulado en un servicio.

### HttpClient y RxJS
- Configuración: `HttpClientModule` (con módulos) o **`provideHttpClient()`** (standalone, forma moderna).
- `get/post/put/delete` devuelven un **`Observable`**. 🔑 **No se ejecuta ninguna petición hasta hacer `subscribe()`**. La respuesta es **JSON por defecto** (`responseType: 'text' | 'blob' | 'arraybuffer'` para otros); `{ observe: 'response' }` para leer headers/status. `HttpHeaders`/`HttpParams`/`HttpRequest` son **inmutables**.
- **RxJS**: programación reactiva = patrón **Observer** + **Iterator** + programación funcional.
  - **Observable** (colección invocable de valores futuros; emite recién cuando alguien se suscribe), **Observer** (callbacks `next`, `error`, `complete`), **Subscription** (ejecución; se cancela con `unsubscribe()`), **Operators** (funciones **puras**: toman un Observable y devuelven otro nuevo).
  - Operadores: `map`, `filter`, `tap` (efecto lateral sin modificar, para log), `catchError`, `retry(n)`, `of(...)` (crea un observable), `throwError`. Se componen con **`pipe()`**.
- Manejo de errores: (1) segundo callback / `error:` del `subscribe`, o (2) `catchError` en el servicio (devolviendo `of([])` no se propaga el error; con `throwError` sí).

```ts
@Injectable({ providedIn: 'root' })
export class UsuarioService {
  private url = `${environment.apiUrl}/usuarios`;
  constructor(private http: HttpClient) {}
  listar(): Observable<Usuario[]> {
    return this.http.get<Usuario[]>(this.url).pipe(retry(2), catchError(() => of([])));
  }
  crear(u: Usuario) { return this.http.post<Usuario>(this.url, u); }
}
// componente
this.service.listar().subscribe({ next: d => this.usuarios = d, error: e => this.msg = 'Error' });
```

### Comunicación entre componentes
- **Padre → hijo**: `@Input() dato` en el hijo; `<app-hijo [dato]="valor">` en el padre.
- **Hijo → padre**: `@Output() cambio = new EventEmitter<boolean>()` + `this.cambio.emit(true)`; en el padre `(cambio)="onCambio($event)"`.
- **Padre accede al hijo**: `@ViewChild(HijoComponent) hijo` — disponible recién en **`ngAfterViewInit()`**.
- **Mediante un servicio compartido** (alcance: el componente que lo provee y sus hijos).
- Hooks de ciclo de vida: `constructor` → `ngOnChanges` → **`ngOnInit`** (cargar datos) → … → `ngAfterViewInit` → `ngOnDestroy` (desuscribirse).

### Interceptores HTTP
- Inspeccionan/transforman **todas** las peticiones salientes y respuestas entrantes (como los **filtros** del backend, pero en el cliente). Se encadenan en el orden declarado.
- Uso típico: **agregar el JWT** a cada request, manejar 401 globalmente, logging.
```ts
intercept(req: HttpRequest<any>, next: HttpHandler) {
  const token = localStorage.getItem('token');
  const authReq = token ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req;
  return next.handle(authReq);                     // req es inmutable → clone()
}
// registro: { provide: HTTP_INTERCEPTORS, useClass: TokenInterceptor, multi: true }
//        o: provideHttpClient(withInterceptors([miInterceptor]))
```

### Signals (Angular 16+)
- `signal(valor)`: wrapper reactivo; se lee como **función** `count()`, se escribe con `.set(v)` / `.update(v => v+1)`.
- `computed(() => count() * 2)`: **solo lectura**, derivado, **lazy y memoizado** (recalcula solo si cambian sus dependencias).
- `effect(() => ...)`: se ejecuta al menos una vez y cada vez que cambian los signals que lee; solo dentro de un contexto de inyección. Raramente necesario.
- Ventaja: Angular sabe exactamente qué cambió y actualiza solo esa parte del template.

### Build, despliegue y ambientes
- Herramientas: **Node.js** (runtime JS), **npm** (paquetes), **Angular CLI** (`ng new`, `ng generate component|service`, `ng serve`, `ng build`).
- `ng serve`: compila, levanta servidor de desarrollo (`localhost:4200`), recarga en vivo, **en memoria**. `ng build` → archivos estáticos en **`dist/`** para desplegar.
- **JIT** (compila en el navegador en runtime) vs **AOT** (compila templates en build time: carga más rápida, errores antes, más seguro). Modo producción: AOT + **bundling** + **minification** + **uglification** + **dead code elimination**.
- **CSR** (render en el navegador, default) vs **SSR** (render en servidor Node por cada request: mejor carga inicial y SEO, más recursos) vs **SSG/prerendering** (HTML generado en build: estático, rápido, solo para contenido poco cambiante).
- **Environments**: `environment.ts` / `environment.prod.ts` con `apiUrl`, etc.; se elige con `ng build --configuration=production`.
- **Conectar Angular con la API** — 3 opciones: (1) Angular en su servidor y API en otro → **requiere CORS**; (2) **proxy de Angular CLI** (solo dev, reenvía `/api`) → sin CORS; (3) Angular **en el mismo servidor** que la API (copiar `dist/` al WAR) → sin CORS.

---

## 9. ⚠️ Docker y CI/CD (Unidad 6)

- **Imagen**: plantilla inmutable de solo lectura (SO base + runtime + app). Se construye desde un **Dockerfile** (`FROM tomcat:10-jdk17`, `COPY target/app.war /usr/local/tomcat/webapps/`, `EXPOSE 8080`). Capas cacheadas.
- **Contenedor**: instancia en ejecución de una imagen; aislado pero comparte el kernel del host (más liviano que una VM).
- **Registry**: repositorio de imágenes (Docker Hub, GitLab Container Registry). `docker build`, `docker run -p 8080:8080`, `docker push/pull`.
- **Volúmenes**: persistir datos fuera del ciclo de vida del contenedor (ej. datos de la BD). **Redes**: comunicar contenedores por nombre de servicio.
- **Docker Compose**: `docker-compose.yml` que levanta varios servicios juntos (backend + BD + front).
- **CI** (integración continua): cada push compila y corre tests automáticamente. **CD** (entrega/despliegue continuo): se genera el artefacto/imagen y se despliega. En GitLab: `.gitlab-ci.yml` con *stages* (build → test → package → deploy) ejecutados por *runners*.
- Ventaja clave: "funciona en mi máquina" = funciona en el servidor (mismo entorno).

---

## 10. Comparaciones que suelen tomar

| Concepto A | Concepto B | Diferencia clave |
|---|---|---|
| Layer | Tier | lógica vs física |
| Jakarta EE | Tomcat/GlassFish | especificación vs implementación |
| JPA | Hibernate | especificación vs implementación |
| JAX-RS | Jersey | especificación vs implementación |
| `GenericServlet` | `HttpServlet` | independiente del protocolo vs HTTP (`doXxx`) |
| `ServletConfig` | `ServletContext` | un servlet vs toda la app |
| `getSession()` | `getSession(false)` | crea si no hay vs devuelve null |
| `sendRedirect` | `forward` | cliente (302, nueva URL) vs servidor |
| Servlet | Filtro | genera la respuesta vs intercepta/transforma |
| Filtro (backend) | Interceptor (Angular) | misma idea: cadena que pre/post procesa pedidos |
| `DriverManager` | `DataSource` | conexión directa vs pool + JNDI, config en el server |
| `Statement` | `PreparedStatement` | SQL armado a mano vs precompilado con `?` (anti SQL injection) |
| EAGER | LAZY | carga al leer el objeto vs al acceder la relación |
| Managed | Detached | sincroniza con BD vs fuera del EntityManager (`merge`) |
| SINGLE_TABLE | JOINED | 1 tabla + nulls vs tabla por clase + joins |
| SOAP | REST | protocolo/WSDL/XML vs estilo arquitectónico/HTTP/JSON |
| POST | PUT | crear (no idempotente) vs actualizar en URI conocida (idempotente) |
| HttpSession | JWT | estado en el servidor vs token stateless en el cliente |
| Sticky session | Session smearing | sesión en un server vs replicada/compartida |
| CSR / SSR / SSG | | navegador / servidor por request / build time |
| JIT | AOT | compila en el navegador vs en el build |
| `@Input` | `@Output` | padre→hijo vs hijo→padre (EventEmitter) |
| Directiva de atributo | estructural (`*`) | cambia comportamiento vs agrega/quita del DOM |
| `providedIn:'root'` | `providers` del componente | singleton vs instancia por componente |

---

## 11. Preguntas tipo final (para practicar)

1. Explique la arquitectura multi-tier de Jakarta EE y la que se usó en el proyecto. ¿Qué es un contenedor y qué servicios brinda?
2. Ciclo de vida de un servlet. ¿Por qué un servlet no es thread-safe? ¿Cómo lo resolvería?
3. ¿Cómo se mantiene una sesión sobre HTTP? ¿Qué pasa si el cliente deshabilita cookies? Sesiones en un cluster.
4. Diferencia entre `sendRedirect`, `forward` e `include`.
5. Para qué sirve un `ServletContextListener`. Dé un ejemplo concreto (ej. crear el `EntityManagerFactory`/pool al iniciar).
6. Escriba un filtro que impida el acceso a `/admin/*` a usuarios no logueados. ¿Cómo se define el orden de los filtros?
7. `DriverManager` vs `DataSource`. ¿Por qué usar `PreparedStatement`?
8. ¿Qué es el patrón DAO y qué ventajas da?
9. Estados de una entidad JPA. ¿Qué pasa si modifico un objeto *managed* sin llamar a ningún método?
10. Mapee una relación bidireccional One-To-Many (dueño, `mappedBy`, fetch por defecto, cascade).
11. Estrategias de herencia en JPA: ventajas y desventajas.
12. Principios de REST. Diseñe la API para la entidad X (URIs, verbos, códigos de respuesta). ¿Qué es idempotencia?
13. Escriba un recurso JAX-RS con GET por id (404 si no existe) y POST (201).
14. ¿Qué es la inyección de dependencias? Scopes de CDI. ¿Cómo se usa en Jersey (HK2)?
15. ¿Qué es CORS? Simple vs pre-flight. ¿Cómo se resuelve en el backend? ¿Cómo se evita?
16. ¿Qué es JWT, cómo está formado y cómo se usa entre Angular y la API?
17. ¿Qué es una SPA? Ventajas frente a una app con servlets que generan HTML.
18. Tipos de data binding en Angular. Tipos de directivas.
19. ¿Cómo se comunican componentes padre e hijo?
20. ¿Qué es un Observable? ¿Cuándo se ejecuta la petición de `HttpClient`?
21. ¿Qué es un Guard y qué es un Interceptor? ¿Qué analogía tienen con el backend?
22. JIT vs AOT; CSR vs SSR vs SSG.
23. ¿Qué es Docker? Imagen vs contenedor. ¿Para qué sirve Docker Compose y CI/CD?
