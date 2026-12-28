# Práctica 3 — Redirecciones, listeners y ServletContext

**Temas:** `forward()` del `RequestDispatcher`; `sendRedirect()`; listeners de contexto; `ServletContext`.

| Ejercicio | Dónde está |
|---|---|
| **1** — servlet `controla` (aplicación `pruebas`) | este proyecto |
| **2** — stock desde `stock.txt` + listener `InicializaStock` | modifica la app de la P2 → [practica2-compras](../practica2-compras/README.md#práctica-3-ejercicio-2--stock-desde-archivo-servletcontext--listener) |

```
practica3-pruebas/
├── pom.xml                              finalName = pruebas → context root /pruebas
└── src/main/
    ├── java/misservlets/
    │   ├── Controla.java                @WebServlet("/controla")
    │   └── HolaServlet.java             @WebServlet("/holaservlet")
    └── webapp/
        ├── inicio.html                  formulario (welcome-file)
        ├── META-INF/context.xml         crossContext="true" (extra)
        └── WEB-INF/web.xml              casi vacío: los servlets van con anotaciones
```
Entrada: http://localhost:8080/pruebas/ (para la opción "Productos" tiene que estar desplegada también `compras`).

---

## Ejercicio 1 — servlet `controla`

[inicio.html](src/main/webapp/inicio.html) tiene 3 radio buttons (`name="destino"`: Servlet Hola, Productos, Google), el campo "Ingrese su nombre" y submit hacia `controla`. [Controla.java](src/main/java/misservlets/Controla.java) lee `destino` y decide.

### "Servlet Hola" → `/holaservlet` (mismo contexto)
**Mecanismo:** `forward()` del `RequestDispatcher`.
```java
request.getRequestDispatcher("/holaservlet").forward(request, response);
```
- Se resuelve **del lado del servidor**: el contenedor le pasa **el mismo request y response** a `HolaServlet`, que responde "Bienvenida Francisco". El navegador no se entera (la URL sigue siendo `/pruebas/controla`) y el parámetro `nombre` sigue disponible.
- Después del `forward`, `controla` no puede escribir nada más en la respuesta.
- Como el request original era POST, `HolaServlet` atiende también `doPost`.

**¿Hay otra manera?**
- `response.sendRedirect("holaservlet?nombre=...")`: el navegador hace un pedido **nuevo** (GET). Hay que pasar el nombre en la URL, porque los parámetros del request original se pierden. Es un viaje de ida y vuelta más.
- `include()`: `controla` incluye la salida de `holaservlet` y después **sigue ejecutándose** (podría agregar más contenido).
- También se puede obtener el dispatcher por nombre: `getServletContext().getNamedDispatcher("HolaServlet")`.

### "Productos" → `/compras/productos` (otro contexto, mismo servidor)
**Mecanismo:** `sendRedirect("/compras/productos")` → respuesta **302** con `Location: /compras/productos`.
- `forward()` de la forma habitual **no puede salir del contexto propio**: `getRequestDispatcher()` resuelve las rutas dentro de `/pruebas`.
- Al llegar a `compras` sin estar logueado, su filtro manda al login. **Las sesiones son por contexto**: la sesión de `/pruebas` no sirve en `/compras`.

**¿Hay otra manera? ¿Qué es el acceso *cross-context*?**
Es la posibilidad de que una aplicación obtenga el **`ServletContext` de otra aplicación del mismo servidor** y le haga `forward`/`include`:
```java
ServletContext compras = getServletContext().getContext("/compras");   // null si no está habilitado
compras.getRequestDispatcher("/productos").forward(request, response);
```
Por seguridad viene deshabilitado: en Tomcat se habilita con `<Context crossContext="true"/>` en el [META-INF/context.xml](src/main/webapp/META-INF/context.xml) de la app que lo usa. Está implementado como **cuarta opción (extra)** del formulario. Al probarlo se ve otro detalle: un `forward` **no pasa por los filtros** del destino salvo que el `filter-mapping` incluya `<dispatcher>FORWARD</dispatcher>` (por eso se agregó en `compras`; si no, se salteaba el control de login).

### "Google" → otro servidor
**Mecanismo:** `sendRedirect("https://www.google.com.ar/search?q=Francisco")` (URL **absoluta**).
- **¿Hay otra manera?** Desde el servidor, no con `forward`: el `RequestDispatcher` solo llega a recursos del **mismo servidor**. Alternativas: que el servlet actúe de *proxy* (pida la página con un cliente HTTP y la reenvíe, cosa que casi nunca conviene) o resolverlo en el cliente con un link o un `<meta http-equiv="refresh">`.

### Otro valor → vuelve a `inicio.html`
`sendRedirect(contextPath + "/inicio.html")`.

### Resultado de las pruebas
```
hola                  -> 200  <h1>Bienvenida Francisco</h1>             (forward)
productos             -> 302  Location: /compras/productos              (redirect a otro contexto)
google                -> 302  Location: https://www.google.com.ar/...   (redirect a otro servidor)
productosCrossContext -> 302  Location: /compras/login.html             (forward cross-context → filtro de compras)
cualquier otro        -> 302  Location: /pruebas/inicio.html
```

## Comparación (pregunta típica de final)

| | `sendRedirect(url)` | `forward(req, res)` | `include(req, res)` |
|---|---|---|---|
| Lo resuelve | el **cliente** (302 + nuevo pedido) | el **servidor** | el **servidor** |
| URL del navegador | cambia | no cambia | no cambia |
| Atributos/parámetros del request | se pierden | se conservan | se conservan |
| Destino | cualquier URL (otro contexto u otro servidor) | mismo contexto (u otro con *cross-context*) | ídem forward |
| El servlet original | termina | no puede seguir escribiendo | **sigue** |
| Pedidos HTTP | 2 | 1 | 1 |

## Ejercicio 2
Ver [practica2-compras → Práctica 3, ejercicio 2](../practica2-compras/README.md#práctica-3-ejercicio-2--stock-desde-archivo-servletcontext--listener): `stock.txt`, `<context-param>`, `ServletContextListener`, `setAttribute`/`getAttribute` en el `ServletContext` y la respuesta sobre el tag `<listener>` del `web.xml`.
