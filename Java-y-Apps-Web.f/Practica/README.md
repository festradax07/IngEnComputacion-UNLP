# Prácticas — Java y Aplicaciones Avanzadas sobre Internet

Resueltas según los enunciados de la cursada 2025 (los PDF están en esta misma carpeta). Cada carpeta tiene su `README.md` con la explicación de cada ejercicio, las respuestas a las preguntas del enunciado y una revisión de lo que se corrigió de la versión anterior.

| Práctica | Tema | Carpeta | URL |
|---|---|---|---|
| 1 | Servlets | [practica1-servlets](practica1-servlets/README.md) | `/misServlets` |
| 2 | Sesiones (changuito de golosinas) | [practica2-compras](practica2-compras/README.md) | `/compras` |
| 3 | Redirecciones, listeners, ServletContext | ej. 1: [practica3-pruebas](practica3-pruebas/README.md) · ej. 2: [practica2-compras](practica2-compras/README.md#práctica-3-ejercicio-2--stock-desde-archivo-servletcontext--listener) | `/pruebas` |
| 4 | JPA, DAO, Hibernate (presupuestos de casamiento) | [practica4-jpa](practica4-jpa/README.md) | `/presupuestos` |
| 5 | Filtros, JDBC, DataSource, DAO | [practica2-compras](practica2-compras/README.md#práctica-5--filtros-jdbc-datasource-y-dao) | `/compras` |
| 6 | REST con JAX-RS (Jersey) | [practica6-rest](practica6-rest/README.md) | `/usuarios-rest/api/usuarios` |
| 7 | Angular: componentes, binding, pipes | [practica7-angular](practica7-angular/README.md) | `:4200` |
| 8 | Angular: router, servicios, HttpClient + API de la P6 | [practica8-angular](practica8-angular/README.md) | `:4200` |

> **¿Por qué la P2, la P3 (ej. 2) y la P5 están juntas?** Porque los enunciados piden modificar *la misma aplicación*: "Realice modificaciones al ejercicio de la práctica 2…" (P3) y "…para todos los recursos de la aplicación compras de la práctica 2" (P5). Cada práctica tiene su propio paquete Java dentro del proyecto.

## Cómo levantar todo

Requisitos: Java 21, Maven y Docker. Node no hace falta para el backend.

```bash
cd Java-y-Apps-Web.f/Practica
./deploy.sh                       # compila las prácticas Java y copia los .war a ./deploy
cd entorno
docker compose up -d --build      # Tomcat 10.1 (:8080) + MySQL 8.4 (:3306)
```
Si el 8080 o el 3306 están ocupados: `TOMCAT_PORT=8088 MYSQL_PORT=3307 docker compose up -d --build`.

- **Tomcat 10.1** = Jakarta EE 10 / Servlet 6.0 (el de la cursada). Cada `.war` copiado a `deploy/` se despliega solo, y el nombre del archivo es el *context root*.
- [entorno/Dockerfile.tomcat](entorno/Dockerfile.tomcat) agrega el driver de MySQL a `tomcat/lib`, porque el DataSource de la P5 lo crea el servidor.
- [entorno/mysql-init.sql](entorno/mysql-init.sql) crea las bases `bodas_servicio` (P4) y `compras` (P5) con sus usuarios.
- Dentro de Docker la base se llama `mysql`, no `localhost`: se pasa como `-Ddb.host=mysql` y lo leen el `context.xml` (P5) y el `EntityManagerFactory` (P4). Desde un Tomcat local (IDE) se usa `localhost` por defecto.

Angular (P7 y P8): `npm install` y `npx ng serve` dentro de `eventosApp/` o `usuariosApp/`. Sin Node: ver el README de cada práctica.

Para bajar todo: `docker compose down` (con `-v` también se borra la base).

## Cómo se verificó

Todo se probó corriendo de verdad: P1 a P6 sobre Tomcat + MySQL con `curl` (incluido el modo sin cookies, los filtros, el log en MySQL y todos los códigos HTTP de la API), y P7/P8 compiladas con `ng build` y abiertas en un navegador. La P8 se probó además contra la API de la P6, con registro, error 409 y habilitación desde la interfaz. Los resultados están en cada README.
