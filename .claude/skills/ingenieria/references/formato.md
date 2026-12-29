# Guías, hojas de repaso e interactivos

Modelo de referencia, ya hecho: `Introduccion-al-Procesamiento-de-Señales/resueltos/P1/`. Miralo antes de la primera guía.

## Dónde va
```
<Materia>/resueltos/
├── README.md            índice: práctica, temas, enlaces
└── P1/                  o parcial-2024-1, TP3…
    ├── <Sigla>-P1-resuelta.tex y .pdf
    ├── verificar.py     controla los resultados
    ├── interactivo.html (opcional)
    └── código           (octave/, src/…, si el ejercicio lo pide)
```
No muevas ni renombres el material que ya está.

## Armar una guía
Desde la raíz del repo:
```bash
bash .claude/skills/ingenieria/scripts/nueva_guia.sh <Materia> P2 IPS ciencias    # o informatica
```
Crea el `.tex` con el estilo común, un `verificar.py` y el README si falta. Nunca pisa archivos.

**Orden de trabajo**: resolver → `verificar.py` → escribir → compilar → mirar las páginas.

Si la guía es larga (más de unas 15 páginas) o es la primera de una materia, hacé un ejercicio, mostralo y preguntá si el
nivel está bien. Rehacer una guía entera cuesta mucho más.

### Partes del documento
1. Cómo usarla, y una tabla con lo que hay que saber. Una página.
2. **Pistas** en su propia página, para que nadie vea la solución sin querer.
3. Resoluciones, con el orden de la sección 5 de `SKILL.md`.

### Qué trae el estilo (`Plantilla-LaTeX/resueltos.sty`)
| Comando | Para |
|---|---|
| `\ejercicio{1}{Título}{temas}{1 a 3}` · `\inciso{a}` | Estructura |
| `enunciado` · `idea` · `error` · `ojo` · `verifica` | Cajas |
| `\begin{recordar}{Mate D: tema}` | Repaso de otra materia |
| `pasos` con `\item` | Pasos numerados |
| `\resultado{…}` | Resultado destacado (modo matemático) |
| `\begin{axis}[senal,…]`, `traza`, `base`, `vid` | Gráficos de señales |

Por área, después de `resueltos`:
- `areas/ciencias.sty`: circuitos (`circuitikz`), unidades con `\un{10}{k\Omega}`, y `region` para sombrear zonas del plano.
- `areas/informatica.sty`: diagramas de secuencia (`\actores`, `\mensaje`, `\perdido`), `\bits{…}`, estilos `nodo` y `estado`.

### Compilar y revisar
```bash
bash .claude/skills/ingenieria/scripts/compilar.sh <ruta al .tex>
```
Compila afuera de la carpeta, avisa desbordes y referencias rotas, copia el PDF al lado del `.tex` y deja las páginas como
imágenes. **Mirálas**: etiquetas pisadas, cajas cortadas y páginas casi vacías no salen en el log.

## `verificar.py`
- Un renglón `OK` o `FALLA` por resultado, y código de salida distinto de cero si algo falla.
- Recalcula por otro camino. Copiar la misma fórmula no verifica nada.
- Al comienzo, cómo se corre. Rápido: menos de un minuto. Azar siempre con semilla fija.
- Si existe `~/.venvs/estudio/bin/python`, tiene SymPy y NumPy.

## Hoja de repaso
Una o dos páginas. Tres bloques: fórmulas **con sus condiciones**, «si ves esto, probá esto», y errores que más cuestan.
Sacá los temas de los parciales de la carpeta y ordená por cuántas veces se tomaron.

## Interactivo
Vale la pena si hay un parámetro que mover o un mecanismo que avanza paso a paso: transformar señales, ventana deslizante,
planificador, relojes lógicos, caché. Si alcanza con una figura, hacé la figura.

- Un solo `.html` sin instalar nada, que se abre con doble clic. Tiene que andar en el celular y en modo oscuro.
- Botones que cargan los incisos de la práctica, y un **desafío** donde haya que predecir antes de ver.
- En informática, controles de avanzar, retroceder y reiniciar, y provocar la falla (perder un mensaje, caer un nodo).
- Los valores tienen que coincidir con los de la guía. Probalo en un navegador antes de entregarlo.
