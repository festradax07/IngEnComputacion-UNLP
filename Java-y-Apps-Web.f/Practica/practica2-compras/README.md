# Aplicación `compras` — Prácticas 2, 3 (ej. 2) y 5

Los enunciados piden **modificar siempre la misma aplicación**: la P2 la crea, la P3 (ej. 2) cambia de dónde salen las golosinas y la P5 le agrega filtros. Por eso las tres prácticas viven en este proyecto, separadas por paquete:

```
practica2-compras/
├── pom.xml                                    finalName = compras  →  /compras
└── src/main/
    ├── java/misservlets/
    │   ├── practica2/                         P2 - sesiones
    │   │   ├── LoginUsr.java  Productos.java  Facturar.java  TerminarSesion.java
    │   │   ├── Carrito.java  ItemCarrito.java (el changuito que vive en la sesión)
    │   │   └── Html.java
    │   ├── practica3/InicializaStock.java     P3 ej. 2 - listener de contexto
    │   └── practica5/                         P5 - filtros y JDBC
    │       ├── FiltroControlaSesion.java  FiltroLogDeAccesos.java  FiltroLenguajeDelCliente.java
    │       ├── LoginMultilenguaje.java  VerAccesos.java
    │       └── dao/  Acceso.java  AccesoDAO.java  AccesoDAOJdbc.java  FactoryDAO.java
    └── webapp/
        ├── login.html                         punto de entrada
        ├── META-INF/context.xml               DataSource de Tomcat (P5)
        └── WEB-INF/
            ├── web.xml                        TODO declarado acá (el orden de los filtros importa)
            ├── recursos/stock.txt             P3
            └── idiomas/texto_es|en|pt.properties   P5
```

**Cómo probar:** `../deploy.sh` y `docker compose up` en `../entorno` (ver el [README general](../README.md)). Entrada: http://localhost:8080/compras/ — usuarios `admin/admin` y `usuario1/clave123`.

### Flujo de la aplicación
```
login.html ──POST──▶ LoginUsr ──válido: sendRedirect──▶ /productos ──POST──▶ /facturar
    ▲                   │                                 ▲   │                 │
    │                   └─inválido: sendRedirect──────┐    │   └──"Salir"──┐     ├─"Seguir comprando"─▶ /productos
    └─────────────────────────────────────────────────┴────┼──────────────┴─────┤
                                                      TerminarSesion ◀──"Salir"─┘
                                                      (invalidate + redirect)
```

---

# Práctica 2 — Sesiones

**Temas:** servlets con sesiones; changuito de compras.

## Ejercicio 1 — Los cuatro componentes

### `login.html`
Formulario con los 4 campos pedidos (usuario, contraseña, apellido y nombres, dirección postal) que hace POST a `LoginUsr`. Es el punto de entrada (es el `welcome-file`).

### `LoginUsr` — autenticación + creación de la sesión
[LoginUsr.java](src/main/java/misservlets/practica2/LoginUsr.java)
- `init(ServletConfig)` llena la `Hashtable<String,String> logins` (clave = usuario, valor = contraseña) recorriendo los **`<init-param>` del servlet** en el `web.xml` con `config.getInitParameterNames()` / `getInitParameter()`. Para agregar un usuario no hace falta recompilar: alcanza con editar el XML.
- Si es válido: `request.getSession(true)` (crea la sesión), guarda **todos** los datos (`usuario`, `apellidoNombres`, `direccion`) con `setAttribute` y hace `sendRedirect` a `/compras/productos`.
- Si es inválido: `sendRedirect` a `login.html`.

> `sendRedirect` responde **302 + `Location`**: es el **navegador** el que hace un pedido nuevo a `/productos`. Por eso la URL cambia en la barra y los datos del request original se pierden (lo que hace falta queda en la sesión).

### `Productos` — formulario con cantidades actualizadas
[Productos.java](src/main/java/misservlets/practica2/Productos.java). Tabla de 3 columnas: golosina, precio unitario (no editables) y un `<input type=number name="cant_<golosina>">` con la cantidad. **El valor inicial de cada campo sale del carrito de la sesión**: la primera vez es 0, y al volver con "Seguir comprando" muestra lo que el usuario ya eligió.

- **Versión P2 original**: las golosinas se cargaban en `init()` desde `<init-param>` del servlet en el `web.xml` (en el XML quedó comentado cómo era).
- **Versión actual (P3 ej. 2.d)**: no hay `init()`; el stock se pide al `ServletContext` (ver más abajo).

### `Facturar` — factura a partir de la sesión
[Facturar.java](src/main/java/misservlets/practica2/Facturar.java). Recibe el POST de Productos, actualiza el **carrito de la sesión** (nombre, cantidad y precio unitario de cada golosina; cantidad 0 = se saca) y después muestra la tabla **leyendo de la sesión**: golosina, cantidad, precio total y el total general. Tiene los links "Seguir comprando" y "Salir".

### `TerminarSesion`
[TerminarSesion.java](src/main/java/misservlets/practica2/TerminarSesion.java): `request.getSession(false)` (sin crear una sesión nueva solo para cerrarla), `invalidate()` y `sendRedirect` a `login.html`. No tiene pantalla.

### El estado en la sesión: [Carrito](src/main/java/misservlets/practica2/Carrito.java)
```java
HttpSession sesion = request.getSession(false);
Carrito c = (Carrito) sesion.getAttribute("carrito");   // getAttribute devuelve Object → cast
if (c == null) { c = new Carrito(); sesion.setAttribute("carrito", c); }
```
`Carrito` e `ItemCarrito` implementan **`Serializable`**: es el requisito para que los atributos de sesión se puedan replicar si la aplicación se distribuye en un cluster (`<distributable/>`, *session smearing*).

## Ejercicio 2 — Navegador sin cookies

**¿Sigue funcionando? No, si no se hace nada.** El contenedor identifica la sesión con el **SESSION ID** (`JSESSIONID`), que por defecto viaja en una **cookie**. Sin cookies, cada pedido llega sin ID, `getSession(false)` devuelve `null` y el usuario vuelve al login después de cada clic.

**Solución: reescritura de URL.** Todas las URLs que genera la aplicación pasan por:
- `response.encodeURL(url)` → links y `action` de formularios;
- `response.encodeRedirectURL(url)` → `sendRedirect`.

Si el navegador **no** devolvió la cookie, estos métodos agregan `;jsessionid=...` a la URL; si la cookie funciona, la dejan igual. Probado con `curl` sin cookies:
```
redirect: http://localhost:8080/compras/productos;jsessionid=9585458DB5443B15996749180A9D6F80
<form ... action='/compras/facturar;jsessionid=9585458DB5443B15996749180A9D6F80'>
```
(En el **primer** redirect el `;jsessionid` aparece siempre: el servidor todavía no sabe si el navegador acepta cookies, así que manda las dos cosas.)

Límite: las páginas HTML estáticas (`login.html`) no pueden reescribir sus links. Acá no importa, porque antes del login no hay sesión.

## Ejercicio 3 — Entrar directo a `Productos` sin autenticarse

**¿Es correcto? No.** Cualquiera que conozca la URL podría usar la aplicación, y además `Productos` fallaría (no hay sesión ni carrito).

**¿Cómo rechazarlo?** Dos opciones:
1. En **cada** servlet: `if (getSession(false) == null || getAttribute("usuario") == null) → sendRedirect(login.html)`. Funciona, pero repite código y es fácil olvidarse en un servlet nuevo (así estaba hecho antes).
2. **Un filtro** mapeado a `/*` que lo haga una sola vez para todos los recursos. Es un requerimiento **no funcional** (seguridad), justo para lo que están los filtros → es el **ejercicio 1 de la Práctica 5**, implementado más abajo.

---

# Práctica 3, ejercicio 2 — Stock desde archivo (ServletContext + listener)

*(El ejercicio 1 de la P3 está en [practica3-pruebas](../practica3-pruebas/README.md).)*

**a)** [WEB-INF/recursos/stock.txt](src/main/webapp/WEB-INF/recursos/stock.txt): 12 golosinas, una por línea, `nombre,precio`. Está dentro de `WEB-INF`, así que no se puede descargar desde el navegador.

**b)** Parámetro de inicialización **de la aplicación** (no de un servlet), antes del primer `<servlet>`:
```xml
<context-param>
  <param-name>stock</param-name>
  <param-value>/WEB-INF/recursos/stock.txt</param-value>
</context-param>
```

**c)** [InicializaStock](src/main/java/misservlets/practica3/InicializaStock.java) implementa **`ServletContextListener`**:
- `contextInitialized()` se ejecuta **una vez, al arrancar la aplicación y antes de atender cualquier pedido**. Lee la ruta con `contexto.getInitParameter("stock")`, abre el archivo con `getResourceAsStream(ruta)` (funciona aunque la app esté empaquetada en un `.war`, a diferencia de `new File(...)`), lo lee línea por línea con un `BufferedReader` y guarda el `Map<String, Double>` con **`contexto.setAttribute("stock", mapa)`** → **alcance aplicación**.
- `contextDestroyed()`: se ejecuta al bajar la app.
- El mapa se guarda como `unmodifiableMap`, porque lo leen muchos threads a la vez.

**¿Qué tag nuevo aparece en el `web.xml` al crear el listener?**
```xml
<listener>
  <listener-class>misservlets.practica3.InicializaStock</listener-class>
</listener>
```
(Con anotaciones sería `@WebListener` en la clase.)

**d)** `Productos` ya no tiene `init()`; en `doGet()` hace:
```java
Map<String, Double> stock = (Map<String, Double>) getServletContext().getAttribute("stock");
```
**e)** `Facturar` toma los precios unitarios del mismo atributo de contexto.

**Ventaja:** la carga se hace una sola vez y la comparten todos los servlets. Antes, el stock era `init-param` de `Productos`, y `Facturar` dependía de que `Productos` se hubiera ejecutado primero.

---

# Práctica 5 — Filtros, JDBC, DataSource y DAO

## Orden de la cadena de filtros
El orden de los `<filter-mapping>` en el [web.xml](src/main/webapp/WEB-INF/web.xml) define el orden del `FilterChain`. Por eso todo se declara en XML: con `@WebFilter` **el orden no está especificado**.
```
pedido ─▶ FiltroLogDeAccesos (/*) ─▶ FiltroLenguajeDelCliente (/loginMultilenguaje) ─▶ FiltroControlaSesion (/*) ─▶ servlet
```
1. El **log** va primero para registrar *todos* los pedidos, incluso los que después rechaza el control de sesión.
2. El de **idioma** solo se mapea a la página que lo necesita.
3. El **control de sesión** va al final.

## Ejercicio 1 — `FiltroControlaSesion`
[FiltroControlaSesion.java](src/main/java/misservlets/practica5/FiltroControlaSesion.java)
```java
HttpSession sesion = request.getSession(false);                 // false: no crear
boolean logueado = sesion != null && sesion.getAttribute("usuario") != null;
if (logueado || excluidos.contains(ruta)) chain.doFilter(req, res);   // sigue la cadena
else response.sendRedirect(ctx + "/login.html");                     // corta la cadena
```
- Si **no se llama a `chain.doFilter()`**, el servlet destino nunca se ejecuta: así se "bloquea".
- **Excepciones:** el enunciado pide excluir `LoginUsr`, pero también hay que excluir **`login.html`**. Si no, la redirección a `login.html` pasaría por el filtro, que volvería a redirigir → **bucle infinito**. La lista va en un `<init-param>` (`excluidos`) que se lee en `init(FilterConfig)`; `FilterConfig` solo está disponible en `init()`.
- Se controla el atributo `usuario` y no solo que exista la sesión, porque una sesión puede existir sin que el usuario se haya logueado.
- **`<dispatcher>REQUEST</dispatcher><dispatcher>FORWARD</dispatcher>`**: por defecto un filtro solo se aplica a pedidos que vienen del **cliente**. Si otra componente hace `forward()` a `/productos` (pasa en la P3 con acceso *cross-context*), el control se saltearía. Con `FORWARD` también se aplica en ese caso (está probado).

## Ejercicio 2 — `FiltroLogDeAccesos` (JDBC + DataSource + DAO)
Registra fecha y hora, **IP** (`getRemoteAddr()`), **recurso** (`getRequestURI()` + query string) y **navegador** (header `User-Agent`) de cada pedido.

**Patrón DAO**
```
FiltroLogDeAccesos ──usa──▶ AccesoDAO (interface) ◀──implementa── AccesoDAOJdbc ──▶ DataSource ──▶ MySQL
                                     ▲
                          FactoryDAO.getAccesoDAO()   (único lugar que sabe qué implementación se usa)
```
- [AccesoDAO](src/main/java/misservlets/practica5/dao/AccesoDAO.java) define `registrar()` y `ultimos(n)`. El filtro **no tiene una línea de SQL**: si mañana se guarda con JPA, solo cambian la implementación y la factory.
- [AccesoDAOJdbc](src/main/java/misservlets/practica5/dao/AccesoDAOJdbc.java):
  - pide la conexión con `ds.getConnection()` y la cierra con *try-with-resources*. Sobre una conexión de pool, `close()` **no la cierra: la devuelve al pool**;
  - usa **`PreparedStatement` con `?`**: sentencia precompilada y **a prueba de SQL injection** (el recurso y el `User-Agent` los controla el cliente);
  - `executeUpdate()` para INSERT y `executeQuery()` + `ResultSet` (`while (rs.next())`) para SELECT.
- Si la base no está disponible, el filtro registra el error con `context.log()` y **deja pasar el pedido**: el log no puede tumbar la aplicación.

**DataSource por JNDI (en vez de `DriverManager`)**
- [META-INF/context.xml](src/main/webapp/META-INF/context.xml) define el `<Resource name="jdbc/compras" type="javax.sql.DataSource" ...>`: URL, usuario, contraseña y tamaño del pool. **Lo crea Tomcat**, no la aplicación.
- El `web.xml` declara que la app lo usa (`<resource-ref>`).
- [FactoryDAO](src/main/java/misservlets/practica5/dao/FactoryDAO.java) lo busca: `new InitialContext().lookup("java:comp/env/jdbc/compras")`.
- Como lo crea el servidor, el **driver JDBC va en `tomcat/lib`**, no en el WAR (lo hace `entorno/Dockerfile.tomcat`).

| `DriverManager` | `DataSource` |
|---|---|
| La app conoce URL, usuario y contraseña | La app solo conoce un **nombre JNDI** |
| Una conexión física nueva en cada pedido (lento) | **Pool** de conexiones reutilizables |
| Cambiar de base = recompilar | Cambiar de base = editar la configuración del servidor |

La tabla `acceso` la crea [entorno/mysql-init.sql](../entorno/mysql-init.sql). Para ver los registros: http://localhost:8080/compras/accesos (extra, requiere login).

## Ejercicio 3 — `FiltroLenguajeDelCliente` + `LoginMultilenguaje`
- El navegador manda **`Accept-Language: en-US,en;q=0.9,es;q=0.8`** (idiomas en orden de preferencia, con pesos `q`).
- [FiltroLenguajeDelCliente](src/main/java/misservlets/practica5/FiltroLenguajeDelCliente.java) recorre `request.getLocales()`, que **ya vienen ordenados por preferencia**, toma el primero que tenemos traducido (`es`, `en`, `pt`; si no hay ninguno, español) y deja **como atributo del request** `archivoTextos = "texto_en.properties"`.
- [LoginMultilenguaje](src/main/java/misservlets/practica5/LoginMultilenguaje.java) lee ese atributo, carga el archivo de `/WEB-INF/idiomas/` en un `Properties` (con `InputStreamReader` UTF-8, por los acentos) y arma el formulario con `t.getProperty("tit")`, `"usr"`, `"pwd"`, etc. El formulario hace POST a `LoginUsr`.
- Se usa el alcance **request** porque el dato solo hace falta durante ese pedido.

Probado:
```
Accept-Language: en-US,en;q=0.9  →  Welcome to the candy store
Accept-Language: pt-BR           →  Bem-vindos à loja de doces
Accept-Language: fr,es;q=0.5     →  Bienvenidos al kiosco de golosinas   (fr no está → es)
```

---

## Para el final (lo que deja esta app)

- **Sesión**: `getSession(true|false)`, `setAttribute`/`getAttribute` (con cast), `invalidate()`, timeout (`<session-timeout>` en **minutos**), cookies vs. reescritura de URL, `Serializable` para cluster.
- **Alcances**: request (idioma), sesión (carrito, usuario) y aplicación (stock).
- **`ServletConfig` vs. `ServletContext`**: `init-param` de un servlet (usuarios) vs. `context-param` de toda la app (ruta del stock).
- **Listener de contexto** para inicializar recursos compartidos al arranque.
- **Filtros**: `doFilter` + `chain.doFilter`, cortar la cadena, orden en el `web.xml`, `init-param` en `FilterConfig`, `<dispatcher>`.
- **JDBC**: DataSource + JNDI + pool, `PreparedStatement`, `executeUpdate`/`executeQuery`, `ResultSet`. **DAO** + Factory.

## Revisión de lo que ya estaba hecho (P2)

| Antes | Ahora |
|---|---|
| Paquete `misServlets`, URL `/Productos`, WAR `practica-2-servlets-ej1` | Paquete `misservlets.practica2`, context root `/compras` y URL `/compras/productos` (la que usa la P3) |
| `Productos` no mostraba las cantidades ya elegidas (las guardaba `Facturar`, pero nadie las leía) | El carrito de la sesión alimenta los campos de `Productos` |
| `Facturar` armaba la tabla desde el request, no desde la sesión | Guarda en la sesión y muestra **desde la sesión**, como pide el enunciado |
| Los precios los ponía `Productos.init()` en el contexto → `Facturar` fallaba si se lo llamaba primero | Los carga el listener al arrancar (P3) |
| Ej. 2 (sin cookies) sin resolver | `encodeURL` / `encodeRedirectURL` en todos los links y redirects |
| Control de sesión repetido en cada servlet **y** en un filtro | Solo en `FiltroControlaSesion` (P5 ej. 1), que también cubre los `FORWARD` |
| `FiltroUsrLanguage` sin servlet que lo usara ni archivos `.properties` | `FiltroLenguajeDelCliente` + `LoginMultilenguaje` + 3 idiomas |
| Faltaba el log de accesos (P5 ej. 2) | DAO + JDBC + DataSource, probado contra MySQL |
