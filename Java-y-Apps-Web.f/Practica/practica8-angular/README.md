# Práctica 8 — Angular (parte 2): gestión de usuarios

**Tema:** capa de presentación de la **gestión de usuarios** del sistema ASIS, en dos etapas: primero con datos de prueba (*mock*) y después con un servicio inyectable que consume la **API REST de la Práctica 6**.

Proyecto: [usuariosApp/](usuariosApp/) (Angular 22, standalone, *zoneless*).

```bash
# 1) Levantar la API de la P6 (Tomcat en :8080) — ver el README general
# 2) Frontend:
cd usuariosApp
npm install
npx ng serve           # http://localhost:4200  (usa environment.development.ts)
```

## Pantallas y rutas — [app.routes.ts](usuariosApp/src/app/app.routes.ts)
| Ruta | Componente | Inciso |
|---|---|---|
| `/` | `Inicio`: links a Nuevo usuario y a la home de cada perfil | b |
| `/registro` | `Registro`: formulario de registración | b.i, c |
| `/admin` | `HomeAdmin`: menú del administrador | b.ii |
| `/admin/usuarios` | `UsuariosListado` | d (+ f) |
| `/admin/usuarios/:id` | `UsuarioDetalle` | e, f |
| `/salud`, `/referente` | homes de Personal de Salud y de Referente de Organización Social | b.ii |
| `**` | redirige a `/` | |

Los perfiles y sus menús salen de la **especificación funcional del ASIS** (Administrador, Personal de Salud, Referente de Organización Social). Las opciones que corresponden al trabajo final aparecen deshabilitadas.

El layout ([app.html](usuariosApp/src/app/app.html)) tiene una barra con `routerLink` / `routerLinkActive` y `<router-outlet />`, donde el router dibuja el componente de la ruta actual.

---

## Etapa 1 — Con datos de prueba (`UsuarioMockService`)

[usuario-mock.service.ts](usuariosApp/src/app/servicios/usuario-mock.service.ts): como pide el enunciado, el listado es una **propiedad estática** (variable de clase) y los métodos son **estáticos**. Los componentes lo usaban **sin inyección**:
```ts
this.usuarios = UsuarioMockService.listar();          // sincrónico
UsuarioMockService.agregar(this.usuario);
UsuarioMockService.cambiarHabilitacion(id, true);
```
Sirve para construir y probar la vista sin backend, pero tiene dos problemas, que resuelve la Etapa 2:
1. los componentes quedan **acoplados** a esa clase concreta (no se puede reemplazar por otra);
2. es **sincrónico**, y los datos de un servidor llegan **asincrónicamente**.

El archivo quedó en el proyecto como referencia; ningún componente lo usa en la versión final.

**c) Registración** — [registro.ts](usuariosApp/src/app/paginas/registro/registro.ts) / [registro.html](usuariosApp/src/app/paginas/registro/registro.html): formulario **template-driven** (`FormsModule`) con DNI, apellido, nombres, domicilio, género y email.
- `[(ngModel)]` en cada campo, con `name` (obligatorio dentro de un `<form>`).
- `#f="ngForm"` es una variable de referencia a la directiva `NgForm`, que sabe si **todo** el formulario es válido: `[disabled]="f.invalid"`.
- `#dni="ngModel"` referencia a un control: `[class.is-invalid]="dni.invalid && dni.touched"` usa sus estados (`touched`, `dirty`, `valid`).
- Validaciones HTML que Angular entiende: `required`, `pattern="\d{7,8}"`, `email`.
- `(ngSubmit)="registrar(f)"`.

**d) Listado** — [usuarios-listado](usuariosApp/src/app/paginas/usuarios-listado/): tabla de Bootstrap con DNI, apellido (pipe `uppercase`) y nombres, email, perfil y estado; filtro "Todos / Pendientes de habilitación".

**e) Detalle** — [usuario-detalle](usuariosApp/src/app/paginas/usuario-detalle/): el `id` llega como **parámetro de ruta** (`/admin/usuarios/:id`) y se lee con `ActivatedRoute`:
```ts
const id = +this.route.snapshot.paramMap.get('id')!;   // los parámetros son string: + lo pasa a número
```
Desde el listado se navega con `[routerLink]="['/admin/usuarios', u.id]"`.

**f) Habilitación/inhabilitación**: botón en el detalle y en cada fila del listado. Los usuarios que se registran quedan **inhabilitados** hasta que un administrador los habilita (así lo pide la especificación del ASIS).

---

## Etapa 2 — Servicio inyectable conectado a la API REST

### a) `UsuarioService` con métodos de instancia
[usuario.service.ts](usuariosApp/src/app/servicios/usuario.service.ts):
```ts
@Injectable({ providedIn: 'root' })        // singleton para toda la app, registrado en el inyector raíz
export class UsuarioService {
  private http = inject(HttpClient);
  private url = `${environment.apiUrl}/usuarios`;

  listar(): Observable<Usuario[]>            { return this.http.get<Usuario[]>(this.url); }
  buscar(id: number): Observable<Usuario>    { return this.http.get<Usuario>(`${this.url}/${id}`); }
  agregar(u: Usuario): Observable<Usuario>   { return this.http.post<Usuario>(this.url, u); }
  cambiarHabilitacion(id: number, habilitado: boolean) {
    return this.http.patch<Usuario>(`${this.url}/${id}`, { habilitado });
  }
}
```
El repo tiene la versión final (2.c). El paso intermedio 2.a sería la misma clase con el arreglo como **propiedad de instancia** y métodos que devuelven `of(this.usuarios)` (RxJS), para que los componentes ya trabajen con `Observable`:
```ts
private usuarios: Usuario[] = [ ... ];
listar(): Observable<Usuario[]> { return of([...this.usuarios]); }
```
Pasar de 2.a a 2.c es cambiar solo el cuerpo de los métodos por llamadas a `HttpClient`, **sin tocar los componentes**. Esa es la ventaja de tener el acceso a datos encapsulado en un servicio.

### b) Inyección en los componentes
```ts
private usuarioService = inject(UsuarioService);   // equivale a constructor(private usuarioService: UsuarioService)
```
Angular tiene su propio **inyector**: el componente declara *qué* necesita y el framework le entrega la instancia. **Ningún componente usa `HttpClient` directamente**: el acceso a datos está encapsulado en el servicio.

### c) Conexión con la API de la P6
- [app.config.ts](usuariosApp/src/app/app.config.ts): `provideHttpClient()` registra `HttpClient` (la forma *standalone* de `HttpClientModule`).
- La URL base sale del **environment**: [environment.development.ts](usuariosApp/src/environments/environment.development.ts) para `ng serve` y [environment.ts](usuariosApp/src/environments/environment.ts) para `ng build`. El CLI los intercambia con `fileReplacements` en `angular.json`.
- **Los métodos devuelven `Observable` y la petición recién se hace con `subscribe()`**:
```ts
this.usuarioService.listar().subscribe({
  next: lista => { this.usuarios.set(lista); this.cargando.set(false); },
  error: () => this.error.set('No se pudo obtener el listado...'),
});
```
- Los errores de la API llegan en `error`. La P6 devuelve `{"error": "..."}` con 400/409, y el registro muestra ese mensaje (por ejemplo, *"Ya existe un usuario con DNI ..."*). `status === 0` significa que no hubo respuesta (servidor caído o bloqueado por CORS).
- **CORS**: la app corre en `localhost:4200` y la API en `localhost:8080`, así que son orígenes distintos. Funciona porque la P6 tiene un `CorsFilter`. El navegador hace un **pre-flight `OPTIONS`** antes de cada `POST` con JSON y antes de cada `PATCH`. Alternativa sin CORS: el **proxy de Angular CLI** (`proxy.conf.json` que reenvía `/api` al 8080).

### ¿Por qué *signals*?
Desde Angular 21 los proyectos nuevos son ***zoneless***: Angular ya no detecta solo los cambios hechos en callbacks asincrónicos. Si en el `subscribe` se hiciera `this.usuarios = lista` (propiedad común), **la vista no se actualizaría**. Por eso el estado que llega por HTTP son **signals** (teoría 11):
```ts
usuarios = signal<Usuario[]>([]);                         // se lee usuarios(), se escribe .set()/.update()
pendientes = computed(() => this.usuarios().filter(u => !u.habilitado).length);   // derivado, memoizado
```
Al hacer `set()`, Angular sabe exactamente qué partes del template dependen de ese signal y solo redibuja esas.

---

## Funcionamiento probado (navegador real contra la API de la P6)
Probado con Chromium headless (Playwright): completó el formulario, registró y habilitó desde el detalle. Access log de Tomcat:
```
OPTIONS /usuarios-rest/api/usuarios     200   ← pre-flight del navegador
POST    /usuarios-rest/api/usuarios     201   ← registro desde el formulario
POST    /usuarios-rest/api/usuarios     409   ← mismo DNI: se muestra "Ya existe un usuario..."
OPTIONS /usuarios-rest/api/usuarios/5   200   ← pre-flight del PATCH
PATCH   /usuarios-rest/api/usuarios/5   200   ← "Habilitar usuario" en el detalle
```
El listado muestra los 4 usuarios con su estado, y el detalle del usuario 5 aparece "Habilitado".

## Para el final
- Router: `Routes`, `<router-outlet>`, `routerLink` (con arreglo de segmentos), `routerLinkActive`, `ActivatedRoute` para parámetros, `**` al final (*first-match wins*).
- DI en Angular: `@Injectable({providedIn: 'root'})` = singleton; `inject()` o inyección por constructor.
- `HttpClient` devuelve `Observable`; **no hay petición sin `subscribe()`**; `next`/`error`.
- Formularios template-driven: `FormsModule`, `ngModel`, `NgForm`, estados de los controles.
- Signals: `signal`, `computed`; por qué hacen falta en una app zoneless.
- Environments; CORS vs. proxy.
- Faltaría para el trabajo final: login + **guard** (`CanActivate`) para proteger `/admin`, e **interceptor** que agregue el JWT a cada pedido.
