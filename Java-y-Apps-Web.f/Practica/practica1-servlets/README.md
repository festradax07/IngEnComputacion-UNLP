# Práctica 1 — Servlets

**Temas:** implementación de servlets; recolección de datos con formularios HTML, procesamiento en un servlet y armado de la respuesta.

| | |
|---|---|
| Aplicación web (context root) | `/misServlets` (lo define `<finalName>` en el `pom.xml`) |
| Paquete | `misservlets` |
| Entrada | http://localhost:8080/misServlets/ |

```
practica1-servlets/
├── pom.xml                         (finalName = misServlets → misServlets.war)
└── src/main/
    ├── java/misservlets/
    │   ├── Bienvenida.java         Ej. 2
    │   ├── ContadorVisitas.java    Ej. 3
    │   ├── LoginUsr.java           Ej. 4
    │   ├── Encuesta.java           Ej. 5
    │   └── Html.java               utilidad para escapar HTML (no es servlet)
    └── webapp/
        ├── index.html              menú con todos los ejercicios
        ├── saludo.html  login.html  mascotas.html  mascotas-select.html
        └── WEB-INF/web.xml         declaración de los 4 servlets
```

> En esta práctica los servlets se declaran en el **`web.xml`** (y no con `@WebServlet`) porque el ejercicio 1 pide analizarlo. En las prácticas siguientes se usan también anotaciones.

---

## Ejercicio 1 — Estructura del proyecto y `web.xml`

El enunciado pide crear dos proyectos, uno con *Dynamic Web Module* **2.5** y otro con **6.0**, y comparar:

| | Servlet 2.5 (Java EE 5) | Servlet 6.0 (Jakarta EE 10) |
|---|---|---|
| `web.xml` | **Obligatorio**: cada servlet necesita su `<servlet>` + `<servlet-mapping>` | **Opcional**: se pueden usar anotaciones (`@WebServlet`, desde Servlet 3.0) |
| Paquete de la API | `javax.servlet.*` | `jakarta.servlet.*` (cambió con Jakarta EE 9) |
| Encabezado | `http://java.sun.com/xml/ns/javaee` … `version="2.5"` | `https://jakarta.ee/xml/ns/jakartaee` … `version="6.0"` |

**Qué hay en `WEB-INF/`**: el `web.xml` (descriptor de la aplicación: todo lo que el contenedor necesita saber), `classes/` (los `.class` compilados) y `lib/` (los `.jar` que usa la app). **Nada de `WEB-INF` se puede pedir desde el navegador**; lo que está en la raíz (`saludo.html`) sí.

Anatomía de la declaración de un servlet ([web.xml](src/main/webapp/WEB-INF/web.xml)):
```xml
<servlet>                                       <!-- 1) se declara: nombre lógico + clase -->
  <servlet-name>Bienvenida</servlet-name>
  <servlet-class>misservlets.Bienvenida</servlet-class>
</servlet>
<servlet-mapping>                               <!-- 2) se mapea el nombre a una URL -->
  <servlet-name>Bienvenida</servlet-name>
  <url-pattern>/bienvenida</url-pattern>
</servlet-mapping>
```
URL final = `http://host:puerto` + **context root** (`/misServlets`) + **url-pattern** (`/bienvenida`).

---

## Ejercicio 2 — `Bienvenida` + `saludo.html`

[Bienvenida.java](src/main/java/misservlets/Bienvenida.java): lee el parámetro con `request.getParameter("nombre")` y escribe la página con el `PrintWriter` de `response.getWriter()` (antes se fija el tipo MIME con `setContentType("text/html;charset=UTF-8")`).

**a)** Con `method="get"` los datos viajan en la URL: `/misServlets/bienvenida?nombre=Francisco`.

**b) ¿Hay que cambiar el servlet al pasar a POST? Sí.** El enunciado pide sobreescribir solo `doGet()`. `HttpServlet.service()` mira el método HTTP y llama a `doPost()`, cuya implementación por defecto responde **405 Method Not Allowed**. Hay que sobreescribir también `doPost()`; lo más común es delegar:
```java
protected void doPost(HttpServletRequest req, HttpServletResponse res) ... { doGet(req, res); }
```
Para leer el parámetro no cambia nada: `getParameter()` funciona igual para GET (query string) y POST (cuerpo del pedido).

**c) `WEB-INF/classes`**: al compilar aparece `misservlets/Bienvenida.class`, respetando la estructura de carpetas del paquete. En el servidor, el WAR desplegado tiene `WEB-INF/classes/misservlets/Bienvenida.class`.

**d) ¿Funciona desde la máquina del compañero?** Con `http://localhost:8080/...` **no**: `localhost` es siempre *la propia máquina*, así que el navegador del compañero busca un Tomcat en su computadora. Hay que usar la **IP** del servidor (`http://192.168.x.x:8080/misServlets/saludo.html`), y además el firewall tiene que dejar pasar el puerto 8080 y Tomcat tiene que escuchar en todas las interfaces (por defecto lo hace).

**e) Estructura del proyecto (IDE/Maven) vs. aplicación desplegada (servidor):**
```
PROYECTO (lo que editamos)               APLICACIÓN DESPLEGADA (webapps/misServlets)
practica1-servlets/                      misServlets/            ← document root (= context root)
├── pom.xml                ─ no se copia ├── index.html           ┐
├── src/main/java/                       ├── saludo.html          │ copiados tal cual
│   └── misservlets/*.java ─ se COMPILA ─┐├── login.html  ...      ┘ desde src/main/webapp
├── src/main/webapp/       ─ se COPIA ──┐│└── WEB-INF/
│   ├── *.html                          ││    ├── web.xml
│   └── WEB-INF/web.xml                 │└──▶ ├── classes/misservlets/*.class
└── target/                             │     └── lib/   (jars de dependencias no "provided")
    ├── classes/  (salida de javac)     └──▶ (todo lo de webapp)
    └── misServlets.war  ── se copia a tomcat/webapps y Tomcat lo expande ──▶
```
Diferencias: en el servidor **no hay código fuente** (`.java`), ni `pom.xml`, ni `src/`; los `.class` pasan a `WEB-INF/classes`; y la raíz pasa a llamarse como el context root.

---

## Ejercicio 3 — `ContadorVisitas` (sin variables de clase)

[ContadorVisitas.java](src/main/java/misservlets/ContadorVisitas.java) usa una **variable de instancia** `private int visitas`.

- **¿Por qué funciona sin `static`?** Porque el contenedor crea **una única instancia** de cada servlet declarado (singleton) y la usa para todos los pedidos. La variable de instancia es, en la práctica, compartida por todos.
- **Resultado con 3 navegadores y el del compañero:** el número **sube para todos**, no es "por usuario". Si abrís dos navegadores y entrás alternando, ves 1, 2, 3, 4… El servlet no distingue clientes (eso es lo que resuelve la sesión, en la Práctica 2).
- **Si el número no cambia** al recargar, es la **caché del navegador** (muestra la página guardada sin hacer el pedido). Por eso el servlet manda `Cache-Control: no-cache, no-store`.
- **Concurrencia:** el contenedor ejecuta `service()` en **varios threads a la vez** sobre la misma instancia. `visitas++` no es atómico (leer, sumar, escribir): dos pedidos simultáneos podrían perder una visita. Por eso el incremento va en `synchronized (this) { ... }`. → *"Los servlets no son thread-safe"*.
- **¿Qué pasa al reiniciar Tomcat o redesplegar?** El contador vuelve a 0: está solo en memoria.

---

## Ejercicio 4 — `LoginUsr` + `login.html`

[LoginUsr.java](src/main/java/misservlets/LoginUsr.java): dos **variables de instancia** (arreglos `usuarios[]` y `claves[]`, con la misma posición para cada par) inicializadas en `init()`, que se ejecuta **una sola vez** al cargar el servlet. `doPost()` recorre los arreglos y responde la página de éxito o la de error con un link a `login.html`.

Usuarios de prueba: `admin/admin`, `francisco/1234`, `invitado/invitado`.

- **Con varios navegadores** cada uno valida por separado y no hay conflicto: los arreglos solo se **leen**, así que compartirlos entre threads es seguro.
- Pero **el servidor no "recuerda"** que alguien se logueó: el próximo pedido llega sin ningún dato del login anterior (HTTP es **sin estado**). Para eso está `HttpSession` → Práctica 2.

---

## Ejercicio 5 — `Encuesta` + `mascotas.html`

[Encuesta.java](src/main/java/misservlets/Encuesta.java): todos los checkbox de [mascotas.html](src/main/webapp/mascotas.html) se llaman `mascotas`, así que el navegador manda el parámetro **repetido** (`mascotas=perro&mascotas=gato`).

- `getParameter("mascotas")` devolvería **solo el primero** → hay que usar **`getParameterValues("mascotas")`**, que devuelve un `String[]` (o `null` si no se marcó ninguno).
- Los totales son un `Map` de instancia, compartido por todos los usuarios → se modifica dentro de `synchronized (votos)`.
- La página muestra la tabla mascota/votos, la más votada con su porcentaje y el link para volver.

**a)** Con varios navegadores los votos se **acumulan** entre todos (misma instancia, igual que el contador).

**b) ¿Hay que modificar el servlet al usar `<select multiple>`?** **No.** [mascotas-select.html](src/main/webapp/mascotas-select.html) usa `<select name="mascotas" multiple>` y el navegador manda **exactamente el mismo formato** (`mascotas=perro&mascotas=gato`). Al servlet no le importa qué control HTML generó el pedido, solo los pares nombre=valor.

---

## Para el final (lo que deja esta práctica)

- Ciclo de vida: `init()` (una vez) → `service()` → `doGet/doPost` (por pedido) → `destroy()`.
- **Una instancia, muchos threads** → las variables de instancia son compartidas → cuidado con la concurrencia.
- `getParameter` vs `getParameterValues`; GET (URL) vs POST (cuerpo); `doGet` y `doPost` son independientes.
- `setContentType` **antes** de `getWriter()`.
- Proyecto ≠ aplicación desplegada; `WEB-INF` no es accesible por HTTP; el WAR es un ZIP con el módulo web.

## Revisión de lo que ya estaba hecho

| Antes | Ahora |
|---|---|
| Solo el ej. 2, en el paquete `com.miempresa` | Ejercicios 2 a 5, en el paquete `misservlets` pedido |
| `hello.html` | `saludo.html`, como pide el enunciado |
| `Bienvenida` sin `doPost` (el inciso b daba 405) | `doPost` delega en `doGet` |
| `HolaServlet` leía el nombre pero no lo usaba | Se sacó: pertenece a la Práctica 3 (está en `practica3-pruebas`) |
| Java 11/14, sin plugin de compilador fijado | Java 21 y `maven-compiler-plugin` 3.13 (el de Maven 3.8 por defecto no compila) |
| El nombre se escribía en el HTML sin escapar | Se escapa (evita que `<script>` en el campo se ejecute) |
