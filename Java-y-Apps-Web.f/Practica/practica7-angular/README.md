# Práctica 7 — Angular

**Tema:** primer proyecto Angular: estructura, componentes, modelo, data binding, directivas y pipes.

Proyecto: [eventosApp/](eventosApp/) (Angular 22, componentes *standalone*).

```bash
cd eventosApp
npm install          # solo la primera vez: baja node_modules (no se sube al repo)
npx ng serve         # http://localhost:4200
```
Sin Node instalado se puede usar Docker:
`docker run --rm -it -p 4200:4200 -v "$PWD":/w -w /w node:22 npx ng serve --host 0.0.0.0`

---

## Ejercicio 1 — Proyecto con angular-cli

**a)** `ng new eventosApp --standalone --routing` (es el comando exacto con el que se generó).

**b, c)** `ng serve` compila en memoria, levanta un servidor de desarrollo en `http://localhost:4200` y recompila solo cada vez que se guarda un archivo.

**d) Estructura del proyecto**
```
eventosApp/
├── angular.json          configuración del CLI: build, serve, estilos globales (Bootstrap va acá)
├── package.json          dependencias npm (@angular/*, rxjs, bootstrap) y scripts
├── tsconfig*.json        configuración del compilador TypeScript
├── public/               archivos estáticos (favicon)
└── src/
    ├── index.html        la ÚNICA página (SPA): contiene <app-root></app-root>
    ├── main.ts           arranque: bootstrapApplication(App, appConfig)
    ├── styles.css        estilos globales
    └── app/
        ├── app.ts        componente raíz (clase + @Component, selector 'app-root')
        ├── app.html      template del componente raíz
        ├── app.css       estilos SOLO de ese componente
        ├── app.config.ts providers de la aplicación (router, HttpClient, ...)
        └── app.routes.ts tabla de rutas (vacía en esta práctica)
```
**Arranque:** el navegador carga `index.html` → `main.ts` llama a `bootstrapApplication(App, appConfig)` → Angular crea el componente `App` y lo dibuja dentro del tag de su selector, `<app-root>`.

Contenido inicial reemplazado: [app.html](eventosApp/src/app/app.html) muestra **"La aplicación Funciona!"**.

## Ejercicio 2 — Bootstrap
```bash
npm install bootstrap --save
```
y en [angular.json](eventosApp/angular.json), `build → options → styles`:
```json
"styles": ["node_modules/bootstrap/dist/css/bootstrap.min.css", "src/styles.css"]
```
Así el CSS queda **global** para toda la aplicación sin tocar `index.html`. `src/styles.css` es para los estilos globales propios; los de cada componente van en su `.css` (Angular los **encapsula**: no afectan a otros componentes).

## Ejercicio 3 — Modelo y componente

**a, b)** `ng generate class evento` (desde `src/app/modelos`) → [evento.ts](eventosApp/src/app/modelos/evento.ts), con `nombre`, `lugar` y `fecha`, todos `string`.

**c)** `ng g c eventos --skip-tests` genera 3 archivos: `eventos.ts` (clase + `@Component`), `eventos.html` (template) y `eventos.css`.

**d)** Variable de instancia en [eventos.ts](eventosApp/src/app/eventos/eventos.ts):
```ts
eventos: Evento[] = [{ nombre: 'Cosquín Rock', lugar: 'Aeroclub Santa María de Punilla', fecha: '02/10/2025' }, ...];
```

**e)** En `app.html`, `<app-eventos></app-eventos>` dibuja el componente. Ese tag es el **`selector`** declarado en `@Component`. Como los componentes son *standalone*, `App` tiene que **importar** a `Eventos` en su arreglo `imports` para poder usar el tag.

**f, g)** [eventos.html](eventosApp/src/app/eventos/eventos.html): tabla con `class="table table-striped table-dark"`, una fila por evento, con **interpolación** `{{ evento.nombre }}`.
```html
@for (evento of eventos; track evento.nombre; let i = $index) {
  <tr><td>{{ i + 1 }}</td><td>{{ evento.nombre }}</td> ... </tr>
}
```
`@for` es el *control flow* de Angular 17+. Es equivalente a `<tr *ngFor="let evento of eventos; let i = index">` (directiva estructural, la forma que muestra la teoría). `track` le dice a Angular cómo identificar cada fila, para no redibujar todo cuando cambia la lista.

**h) Pipe de fecha:** `{{ evento.fecha | date: 'dd/MM/yyyy' }}`.
- Un **pipe** transforma un valor solo para mostrarlo, sin modificar el dato.
- El componente tiene que importar `DatePipe`.
- ⚠️ Las fechas del enunciado están en formato **MM/DD/YYYY** (el que entiende `new Date()` de JavaScript): `'02/10/2025'` es el **10 de febrero** (cuando se hace el Cosquín Rock), no el 2 de octubre. Con el pipe se ve `10/02/2025`.

## Ejercicio 4 — Calculadora
[calculadora.ts](eventosApp/src/app/calculadora/calculadora.ts) + [calculadora.html](eventosApp/src/app/calculadora/calculadora.html) (`ng g c calculadora`, también dibujado en `app.html`).

| Qué | Cómo | Tipo de binding |
|---|---|---|
| 2 campos de entrada | `<input type="number" [(ngModel)]="operando1">` | **two-way** (vista ⇄ componente) |
| 4 botones | `<button (click)="calcular('+')">+</button>` | **event binding** (vista → componente) |
| Resultado | `{{ resultado }}` y `[hidden]="!resultado"` | **interpolación** y **property binding** (componente → vista) |

`ngModel` es una directiva de **`FormsModule`**: si no se agrega a los `imports` del componente, el template no compila (*"Can't bind to 'ngModel' since it isn't a known property of 'input'"*). Se contempla la división por cero.

## Resultado
Verificado compilando (`ng build`) y abriendo la app en un navegador: se ven el mensaje inicial, la tabla oscura de Bootstrap con las fechas formateadas por el pipe (10/02/2025, 30/03/2025, 05/04/2025, 12/10/2025) y la calculadora.

## Para el final
- **SPA**: una sola página; Angular reemplaza partes del DOM.
- Componente = clase TS + **decorator** `@Component` (metadatos: selector, template, estilos) + template.
- Los 4 bindings: `{{ }}`, `[prop]`, `(evento)`, `[(ngModel)]`.
- Directivas estructurales (`*ngIf`/`*ngFor` o `@if`/`@for`) vs. de atributo (`ngModel`, `ngClass`). Pipes.
- TypeScript se **transpila** a JavaScript; `ng serve` (desarrollo, en memoria) vs. `ng build` (genera `dist/` para desplegar).
