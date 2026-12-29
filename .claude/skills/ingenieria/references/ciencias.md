# Enfoque ciencias

Para ejercicios donde hay que modelar y calcular: matemática, física, señales, probabilidad, electrónica, control, y la
parte cuantitativa de redes o de tiempo real.

## Dónde se traba la gente
Ubicá en cuál de estos puntos está el problema antes de explicar. Cada uno pide otra ayuda.

| Traba | Se nota en | Qué ayuda |
|---|---|---|
| **Modelar** | «no sé cómo arrancar» | Un dibujo, lista de datos e incógnita, y qué principio los une |
| **Elegir herramienta** | Prueba fórmulas al azar | Señales que delatan el método («simetría → Gauss») |
| **Base previa** | Se pierde en un paso «obvio» | Repaso de dos líneas, ahí mismo |
| **Cuentas** | El planteo está bien, el número no | Mostrar el primer renglón que falla |
| **Interpretar** | Llega al número y no sabe qué dice | Caso límite, gráfico, comparación con algo conocido |

## Pasos
1. **Dibujar y nombrar.** Ejes, sentidos, regiones, signos. Con regiones (dentro/fuera, `t<0`/`t>0`), se declaran al principio.
2. **Listar datos con unidades** en SI, y la incógnita con la unidad que tiene que dar.
3. **Decir la ley y por qué vale acá.** Las hipótesis importan más que la fórmula: simetría, linealidad, independencia,
   convergencia, régimen permanente.
4. **Desarrollar en letras** hasta el final y reemplazar números una sola vez. Se ven las simplificaciones y se controlan
   las unidades.
5. **Mostrar toda cuenta que no se haga de memoria.** Si se usa una identidad, escribirla.
6. **Controlar**: unidades, signo, orden de magnitud y un caso límite (¿qué pasa si r → ∞, si R = 0, si n = 0?).

## Demostraciones
- Escribir qué se sabe y a qué hay que llegar, antes de la primera línea.
- Decir la estrategia: directa, por el absurdo, contraejemplo, inducción.
- Marcar dónde se usa cada hipótesis. Si una no se usó, sobra o hay un error.
- Probar el enunciado con un caso concreto antes de demostrarlo. A veces falta una hipótesis.

## Verificar por otro camino
- Simbólico (SymPy) si se resolvió a mano; numérico si se resolvió simbólico.
- Integrales y sumas: cuadratura o suma directa con valores cualquiera de los parámetros, incluidos los negativos.
- Funciones por tramos: comparar con la definición en una grilla fina, y mirar los bordes.
- Probabilidad: simulación de Monte Carlo con semilla fija, contra el valor exacto.
- Circuitos: balance de potencia y otra malla o nodo.
- Ecuaciones: reemplazar la solución en la ecuación original y en las condiciones iniciales.

## Gráficos que valen la pena
El que muestra **por qué**: la superficie gaussiana sobre la carga, la señal antes y después, las regiones del plano
complejo, el área bajo la densidad. Un gráfico que solo decora se saca.
