# IPS: prácticas resueltas

La teoría, desarrollada tema por tema y con un resumen por capítulo, está en [el libro de IPS](../libro/IPS-libro.pdf).

| Práctica | Temas | Guía | Interactivo |
|---|---|---|---|
| 1 | Señales VIC y VID, delta de Dirac, periodicidad, energía y potencia | [IPS-P1-resuelta.pdf](P1/IPS-P1-resuelta.pdf) | [interactivo.html](P1/interactivo.html) |
| 2 | Sistemas: linealidad, invarianza, causalidad, memoria, estabilidad, cascadas, filtro de mediana | [IPS-P2-resuelta.pdf](P2/IPS-P2-resuelta.pdf) | [interactivo.html](P2/interactivo.html) |
| 3 | Sistemas lineales: respuesta al impulso, convolución, promedio móvil, formas directas I y II, FIR e IIR | [IPS-P3-resuelta.pdf](P3/IPS-P3-resuelta.pdf) | [interactivo.html](P3/interactivo.html) |
| 4 | Transformada y serie de Fourier, respuesta en frecuencia, señales periódicas a través de sistemas | [IPS-P4-resuelta.pdf](P4/IPS-P4-resuelta.pdf) | [interactivo.html](P4/interactivo.html) |

Es material de estudio hecho por alumnos, no por la cátedra. Si encontrás un error, abrí un issue.

**Para estudiar:** intentá el ejercicio, después leé la pista (sección 1 del PDF) y recién al final la resolución. Las cajas violetas repasan lo que se usa de Mate D y Análisis.

**Qué hay en cada carpeta**
- `IPS-Pn-resuelta.tex` y `.pdf`: la guía.
- `interactivo.html`: laboratorio para mover señales y sistemas. Desde el de la práctica 2, cada sección trae dudas frecuentes. Se descarga y se abre con doble clic en el navegador, sin instalar nada.
- `octave/`: los scripts de los ejercicios con Octave. Se corren desde esa carpeta.
- `verificar.py`: comprueba los resultados por cálculo (necesita `numpy` y, en la práctica 1, `sympy`).

**Para recompilar**, desde la carpeta de la práctica: `latexmk -pdf IPS-P1-resuelta.tex`. El estilo está en [Plantilla-LaTeX](../../Plantilla-LaTeX/resueltos.sty).
