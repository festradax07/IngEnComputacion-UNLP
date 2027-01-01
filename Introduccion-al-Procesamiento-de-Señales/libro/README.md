# IPS: el libro

La teoría desarrollada, un capítulo por tema: definiciones, demostraciones, ejemplos resueltos y errores típicos: [IPS-libro.pdf](IPS-libro.pdf).
Cada capítulo cierra con **Resumen: lo importante** y una autoevaluación. Al final hay una tabla que dice en qué sección está cada
diapositiva de la cátedra, y las diferencias encontradas.

| Capítulo | Tema de la cátedra | Práctica | Interactivo |
|---|---|---|---|
| 1. Señales | 1 | [P1](../resueltos/P1/IPS-P1-resuelta.pdf) | [Laboratorio de señales](../resueltos/P1/interactivo.html) |
| 2. Sistemas | 2 | [P2](../resueltos/P2/IPS-P2-resuelta.pdf) | [Laboratorio de sistemas](../resueltos/P2/interactivo.html) |
| 3. Sistemas lineales | 3 | [P3](../resueltos/P3/IPS-P3-resuelta.pdf) | [Laboratorio de convolución](../resueltos/P3/interactivo.html) |
| 4. Análisis en frecuencia, continuo | 4 | [P4](../resueltos/P4/IPS-P4-resuelta.pdf) | [Laboratorio de Fourier](../resueltos/P4/interactivo.html) |

Faltan: frecuencia en discreto (5), muestreo (6), TDF (7), Laplace y Z (8).

El PDF enlaza a los interactivos con rutas relativas: para que abran, descargá la carpeta completa de la materia.

**Para agregar un capítulo:** creá `capitulos/5-….tex`, sumalo con `\input` en `IPS-libro.tex` y poné sus respuestas en
`capitulos/respuestas.tex`. Usá `\diapos{2 a 7}` debajo de cada título, `\begin{demo}` para las demostraciones, cerrá con
`\resumen` y `\preguntas`, y agregá las diapositivas a la tabla de `capitulos/control.tex`. Desde la raíz del repo, se compila con
`bash .claude/skills/ingenieria/scripts/compilar.sh Introduccion-al-Procesamiento-de-Señales/libro/IPS-libro.tex`.

Es material de estudio hecho por alumnos, no por la cátedra.
