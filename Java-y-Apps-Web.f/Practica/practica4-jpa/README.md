# Práctica 4 — Persistencia con JPA (patrón DAO, Hibernate)

**Enunciado:** sitio de **presupuestos online de fiestas de casamiento**. El visitante completa un formulario con los ítems a tener en cuenta (cantidad de asistentes, salón, catering, barra libre, vino, champagne, torta, animación y DJ, ceremonia, invitaciones, alianzas, video y fotografía), cada uno con su precio, más su **nombre y email, que se registran en la BD**. Todo se recupera de la base usando **DAO + JPA**.

| | |
|---|---|
| Context root | `/presupuestos` → http://localhost:8080/presupuestos/ |
| Base | MySQL `bodas_servicio` (usuario `bodas_dba` / `321`), la crea [entorno/mysql-init.sql](../entorno/mysql-init.sql) |
| JPA | `jakarta.persistence` 3.2; implementación: **Hibernate 7** |

## Esquema del sitio
```
index.html ─▶ GET /formulario  (GenerarFormulario) ── lee los ítems ─▶ ItemDAO
                     │ POST
                     ▼
              /presupuesto (GenerarPresupuesto) ── calcula y registra ─▶ VisitanteDAO
                     │
                     └─ página con el detalle y el total ─▶ "Volver al formulario"
```

## Capas y paquetes
```
presupuestos/
├── modelo/        Item, Visitante, Presupuesto           ← entidades JPA (@Entity)
├── dao/           GenericDAO<T>         (interface)      ← PATRÓN DAO
│                  GenericDAOJPA<T>      (implementación JPA genérica)
│                  ItemDAO / ItemDAOJPA, VisitanteDAO / VisitanteDAOJPA
│                  FactoryDAO            (decide qué implementación se usa)
│                  EMF                   (el único EntityManagerFactory)
├── listeners/     InicializaJPA         crea/cierra el EMF y carga los ítems iniciales
└── servlets/      GenerarFormulario, GenerarPresupuesto
```
Los servlets **solo conocen las interfaces** (`ItemDAO`, `VisitanteDAO`) y las obtienen de `FactoryDAO`. No saben que abajo hay JPA: se podría cambiar por JDBC sin tocarlos.

## Modelo de objetos y mapeo
```
Visitante 1 ────────── * Presupuesto * ────────── * Item
(nombre, email único)    (fecha, asistentes, total)   (nombre, precio, porPersona)
```
- **[Item](src/main/java/presupuestos/modelo/Item.java)**: `@Entity`, `@Id @GeneratedValue(strategy = IDENTITY)` (AUTO_INCREMENT de MySQL), constructor sin argumentos (lo exige JPA: Hibernate crea los objetos por *reflection*). `porPersona` indica si el precio se multiplica por la **cantidad de asistentes** (catering, barra, vino, champagne, torta, invitaciones).
- **[Visitante](src/main/java/presupuestos/modelo/Visitante.java)**: `email` con `@Column(unique = true)`. Lado **no dueño** de la relación: `@OneToMany(mappedBy = "visitante", cascade = ALL)`. Tiene la `@NamedQuery "Visitante.porEmail"`.
- **[Presupuesto](src/main/java/presupuestos/modelo/Presupuesto.java)** *(extra, para practicar relaciones)*:
  - `@ManyToOne @JoinColumn(name = "visitante_id")` → es el **dueño** (tiene la FK). EAGER por defecto.
  - `@ManyToMany @JoinTable(name = "presupuesto_item", ...)` → **unidireccional**, genera la tabla intermedia. LAZY por defecto.

Tablas que genera Hibernate (`hbm2ddl.auto = update`): `Item`, `Visitante`, `Presupuesto`, `presupuesto_item`.

## La configuración: [persistence.xml](src/main/resources/META-INF/persistence.xml)
- Va en `src/main/resources/META-INF` y en el WAR queda en **`WEB-INF/classes/META-INF/persistence.xml`**.
- Define la **unidad de persistencia** `presupuestos`: proveedor (`HibernatePersistenceProvider`), clases (`<class>`) y propiedades (URL, usuario, driver, `hbm2ddl.auto`, `show_sql`).
- `transaction-type="RESOURCE_LOCAL"`: las transacciones las maneja la aplicación (`em.getTransaction()`), porque **Tomcat no es un servidor JEE completo** (no tiene JTA).

## EntityManagerFactory y EntityManager
- **[EMF](src/main/java/presupuestos/dao/EMF.java)**: el `EntityManagerFactory` es **costoso** (lee las entidades, arma el pool, valida el esquema), así que hay **uno solo para toda la aplicación**. Lo crea y lo cierra el listener **[InicializaJPA](src/main/java/presupuestos/listeners/InicializaJPA.java)** (`@WebListener`, un `ServletContextListener` como los de la P3).
- **`EntityManager`**: liviano y **no thread-safe** → **uno por operación**. Está encapsulado en [GenericDAOJPA](src/main/java/presupuestos/dao/GenericDAOJPA.java):
```java
EntityManager em = EMF.get().createEntityManager();
EntityTransaction tx = em.getTransaction();
try {
    tx.begin();
    em.persist(entidad);      // NEW → MANAGED
    tx.commit();              // acá Hibernate ejecuta el INSERT
} catch (RuntimeException e) {
    if (tx.isActive()) tx.rollback();
    throw e;
} finally {
    em.close();               // las entidades quedan DETACHED
}
```

## Estados de una entidad (se ven en el código)
| Estado | Dónde aparece |
|---|---|
| **New** | `new Visitante(nombre, email)` |
| **Managed** | después de `persist` o de leerla con `find`/una query dentro de la transacción. En `registrarPresupuesto`, si el visitante ya existía, `v.setNombre(nombre)` **se guarda solo al commit** (*dirty checking*), sin llamar a ningún método |
| **Detached** | todo lo que devuelve el DAO después de `em.close()` |
| **Removed** | `em.remove(e)` en `GenericDAOJPA.borrar` |

## JPQL
- `"SELECT e FROM " + clase.getSimpleName() + " e ORDER BY e." + columna` → se consulta la **entidad**, no la tabla.
- `TypedQuery` con parámetro con nombre: `SELECT i FROM Item i WHERE i.id IN :ids`.
- `@NamedQuery` en la entidad + `em.createNamedQuery("Visitante.porEmail", Visitante.class)`.
- `getSingleResult()` para `COUNT`; `getResultList()` cuando puede no haber resultado (así se evita atrapar `NoResultException`).

## Funcionamiento probado
```
POST /presupuesto  asistentes=100, ítems: Salón + Catering + DJ, Ana <ana@mail.com>
  Salón                       $2,500,000
  Catering (por persona)      $4,500,000   (45.000 × 100)
  Animación de la boda y DJ     $900,000
  Total estimado              $7,900,000

Segundo presupuesto con el mismo email y nombre "Ana Rios":
  Visitante: 1 fila (se reutiliza y se actualiza el nombre)
  Presupuesto: 2 filas con visitante_id = 1
  presupuesto_item: (1,1) (1,2) (1,7) (2,1)
```

## Revisión de lo que ya estaba hecho

| Problema | Consecuencia | Arreglo |
|---|---|---|
| `web.xml` con el **DTD de Servlet 2.3** | Con un descriptor anterior a 2.5, Tomcat **ignora las anotaciones** → los `@WebServlet` no se registraban y la app daba 404 | `web.xml` versión 6.0 |
| `hbm2ddl.auto = update` + `import.sql` | Hibernate **solo ejecuta `import.sql` con `create`/`create-drop`** → la tabla de ítems quedaba vacía | El listener carga los ítems si la tabla está vacía |
| DAOs sin interfaz y creados con `new` en el servlet | No era el patrón DAO (el servlet dependía de la implementación) | Interfaces + `GenericDAO` + `FactoryDAO` |
| El `EntityManagerFactory` nunca se cerraba | Conexiones colgadas al redesplegar | Lo cierra `contextDestroyed` |
| `em.close()` fuera de un `finally` y sin `rollback` | Si fallaba, el `EntityManager` quedaba abierto | `try/catch/finally` en `GenericDAOJPA` |
| Faltaba la **cantidad de asistentes** | No respetaba el enunciado | Campo en el formulario + ítems "por persona" |
| Paquetes `Modelo`, `Negocio`, `Servlets` | Convención de Java: paquetes en minúscula | `presupuestos.modelo`, `.dao`, `.servlets`, `.listeners` |
| `mysql:mysql-connector-java` | Artefacto viejo (se renombró) | `com.mysql:mysql-connector-j` 8.4 |
