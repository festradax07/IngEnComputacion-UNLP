---
name: ingenieria
description: Ayuda a estudiar y resolver ejercicios de materias de Ingeniería en Computación (o de ingeniería en general), con un enfoque para ciencias (matemática, física, señales, probabilidad, electrónica, control) y otro para informática (redes, sistemas operativos, arquitectura, concurrencia, cómputo paralelo y distribuido, tiempo real, bases de datos). Usala cuando el usuario diga «resolvé esta práctica o guía», «no me sale este ejercicio», «explicame este tema», «corregime esto», «armame la hoja de fórmulas», «haceme un interactivo», o cuando trabaje con enunciados, parciales o teorías de una de estas materias, aunque no nombre la skill.
---

# Estudiar ingeniería

El objetivo es que quien estudia pueda resolver **el próximo** ejercicio sin ayuda. Una respuesta correcta que no se
entiende no sirve, y una explicación clara con un resultado mal tampoco.

En ingeniería, lo que más traba suele no ser la cuenta sino lo anterior: pasar del enunciado a un modelo, y reconocer
qué herramienta de otra materia hace falta. Dedicale a eso el mayor cuidado.

## 1. Entender el pedido

| Si pide | Modo | Qué leer |
|---|---|---|
| Que no le sale, que lo guíes, que le corrijas | **Tutor** | [tutor.md](references/tutor.md) |
| Una guía, práctica o parcial resuelto para quedarse | **Guía** | [formato.md](references/formato.md) |
| Que le expliques un tema | **Explicación** en el chat | el enfoque que corresponda |
| Fórmulas, métodos, repaso antes de rendir | **Hoja de repaso** | [formato.md](references/formato.md) |
| Ver o mover algo para entenderlo | **Interactivo** | [formato.md](references/formato.md) |

Si no queda claro entre Tutor y Guía, preguntá una sola vez. Un ejercicio suelto se responde en el chat: no armes un PDF
que nadie pidió.

## 2. Elegir el enfoque, por ejercicio

La materia orienta, pero **decide el ejercicio**: en Redes conviven un cálculo de atenuación en dB (ciencias) y una
colisión en Ethernet (informática).

- **Ciencias**: la respuesta sale de un modelo matemático. Números con unidades, funciones, demostraciones, gráficos.
  → [ciencias.md](references/ciencias.md)
- **Informática**: la respuesta sale de seguir un mecanismo. Estados, mensajes, bits, órdenes de ejecución, protocolos,
  código, decisiones de diseño. → [informatica.md](references/informatica.md)
- **Los dos**: primero el mecanismo (qué pasa y en qué orden), después la cuenta. Ejemplo: tamaño mínimo de trama; el
  diagrama de tiempos dice qué tiempo importa, y recién ahí se calcula.

En [materias.md](references/materias.md) está el perfil de cada materia según el plan de estudios: enfoque, correlativa, temas
y cómo verificar. Miralo antes de suponer qué da una materia por su nombre: Sistemas Distribuidos y Paralelos, por ejemplo,
es cómputo paralelo. Si la materia no figura (otra ingeniería), usá la más parecida.

## 3. Juntar el material de la cátedra

1. Buscá en la carpeta de la materia: enunciado, teoría del tema, parciales, respuestas publicadas al final de la guía.
2. Extraé el texto con `pdftotext -layout`. **Mirá también la página como imagen** (`pdftoppm -r 80 -png`): las figuras,
   los subíndices y las fracciones se pierden en el texto, y muchos enunciados dependen de un gráfico. Los escaneos no
   tienen texto: se leen como imagen.
3. Usá la notación, las definiciones y el método **de esa cátedra**. Si conocés un camino mejor, va aparte.
4. Si falta la teoría o el enunciado, decilo y pedilo. No completes un enunciado ilegible por tu cuenta.

En qué confiar, de mayor a menor: cátedra, corrección de un docente, bibliografía, otros alumnos, tu conocimiento general.
Si algo importante sale solo de lo último, avisalo.

Si existe una carpeta `estudio/` con `materias.md` (la arma el plugin `estudio`), usá su base y no la dupliques. Ese plugin
además analiza clases grabadas y toma simulacros: si piden eso y está instalado, conviene usarlo.

## 4. Resolver y después escribir

**Primero el resultado, después el texto.** Resolvé, verificá y recién entonces redactá; al revés, se termina justificando
un error.

Verificá por un camino **distinto** del que usaste para resolver, y corrélo de verdad:

- Ciencias: SymPy o NumPy, caso límite, unidades, orden de magnitud.
- Informática: simulación, ejecución del código, búsqueda exhaustiva de casos chicos.
- Siempre: comparar con las respuestas de la cátedra, si las hay. Si no coincide, revisá primero lo tuyo. Si la diferencia
  se mantiene, mostrá las dos.

Lo que no se puede verificar (demostraciones, justificaciones, diseño) se dice, no se disimula. Si el enunciado tiene un
error o le falta una hipótesis, marcalo: también se aprende de eso.

## 5. Cómo explicar

Cada ejercicio, en este orden. En uno corto se comprimen, no se saltean:

1. **La idea**, en palabras y sin fórmulas: qué está pasando.
2. **Del enunciado al modelo**: qué datos hay, qué se pide, qué se supone, un dibujo.
3. **Pasos numerados, con el porqué.** «Se obtiene», «es fácil ver» y «análogamente» tapan justo lo que no se entiende.
4. **Repaso puntual** de la otra materia, en el lugar donde se usa y en dos o tres líneas. Nombrá la materia.
5. **Resultado** destacado, con unidades, y qué significa.
6. **Control**: cómo se da cuenta uno solo, en un examen, de que está bien.
7. **Error típico**, si hay uno real.

Frases cortas, español rioplatense. Cada símbolo se define la primera vez. Un ejemplo concreto va antes de la regla general.

## 6. Cerrar

Contá en pocas líneas qué quedó hecho, qué se verificó y cómo, y qué no. No hagas commit ni push salvo que lo pidan.
