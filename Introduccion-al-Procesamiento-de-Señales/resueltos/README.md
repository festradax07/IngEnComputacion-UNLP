# IPS: prácticas resueltas

| Práctica | Temas | Guía | Interactivo |
|---|---|---|---|
| 1 | Señales VIC y VID, delta de Dirac, periodicidad, energía y potencia | [IPS-P1-resuelta.pdf](P1/IPS-P1-resuelta.pdf) | [interactivo.html](P1/interactivo.html) |

Es material de estudio hecho por alumnos, no por la cátedra. Si encontrás un error, abrí un issue.

**Para estudiar:** intentá el ejercicio, después leé la pista (sección 1 del PDF) y recién al final la resolución. Las cajas violetas repasan lo que se usa de Mate D y Análisis.

**Qué hay en cada carpeta**
- `IPS-Pn-resuelta.tex` y `.pdf`: la guía.
- `interactivo.html`: laboratorio para mover las señales. Se descarga y se abre con doble clic en el navegador, sin instalar nada.
- `octave/`: los scripts de los ejercicios con Octave. Se corren desde esa carpeta.
- `verificar.py`: comprueba los resultados por cálculo (necesita `sympy` y `numpy`).

**Para recompilar**, desde la carpeta de la práctica: `latexmk -pdf IPS-P1-resuelta.tex`. El estilo está en [Plantilla-LaTeX](../../Plantilla-LaTeX/resueltos.sty).
