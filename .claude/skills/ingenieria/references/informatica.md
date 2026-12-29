# Enfoque informática

Para ejercicios donde hay que seguir o diseñar un mecanismo: redes, sistemas operativos, arquitectura, concurrencia,
cómputo paralelo, sistemas distribuidos, tiempo real, archivos, bases de datos. Para programación pura, el código comentado ya enseña: acá
importa **por qué funciona y qué pasa cuando algo falla**.

## Dónde se traba la gente
| Traba | Se nota en | Qué ayuda |
|---|---|---|
| **Memorizó el nombre, no el problema** | Define TCP, no sabe para qué sirve el número de secuencia | Mostrar qué se rompe **sin** el mecanismo |
| **No ve el tiempo** | Razona como si todo pasara a la vez | Diagrama con el eje del tiempo, un evento por línea |
| **Solo mira el caso feliz** | «Anda» | Buscar la intercalación, la pérdida o la caída que lo rompe |
| **Confunde capas o niveles** | Mezcla MAC con IP, proceso con hilo | Una tabla: quién lo hace, sobre qué unidad, con qué dirección |
| **Unidades** | Resultado mil veces más grande | bit/byte, k = 1000 o 1024, ms/µs, transmisión y propagación |

## Pasos
1. **Qué problema resuelve** el mecanismo, y qué pasaría sin él.
2. **Actores y estado**: quiénes participan, qué sabe cada uno, qué guarda, valores iniciales. La mitad de los errores en
   sistemas distribuidos es suponer que un nodo sabe algo que nadie le avisó.
3. **Traza paso a paso**: tabla o diagrama, con **un solo cambio por fila** y el motivo al lado.
4. **Caso que rompe**: pérdida, duplicado, reordenamiento, caída, empate, intercalación mala, buffer lleno.
5. **La cuenta**, si la hay, sale del diagrama: qué intervalo se mide y por qué ese.
6. **Conclusión** con las palabras de la teoría: qué propiedad se cumple y cuál se resigna.

## Según el tipo de ejercicio
- **Protocolos y redes**: diagrama de secuencia. Separar siempre tiempo de transmisión (L/R) de propagación (d/v). En
  tramas hexadecimales, marcar los campos con su largo antes de interpretar.
- **Códigos y bits** (CRC, Hamming, direcciones): la división o la máscara completa, alineada, sin saltear renglones.
- **Planificación** (SO, tiempo real): Gantt, y al lado la cola en cada instante. Decir cómo se desempata.
- **Concurrencia**: qué se comparte, qué invariante hay que cuidar, qué línea lo protege. Revisar exclusión mutua,
  deadlock, inanición y demora innecesaria, **una por una**. Mostrar la intercalación que rompe la versión ingenua.
- **Memoria y arquitectura**: tabla por ciclo o por acceso; descomponer la dirección en bits antes de contar fallos.
- **Cómputo paralelo** (Pthreads, OpenMP, MPI, GPU): qué se reparte, quién necesita datos de quién y quién espera. Partir del
  secuencial **optimizado**: comparar contra uno malo infla el speedup. Al calcular speedup y eficiencia, decir qué tiempo se
  mide, y explicar de dónde sale la pérdida (parte secuencial, comunicación, desbalance, caché).
- **Sistemas distribuidos** (relojes, consenso, réplicas): escribir primero el modelo: ¿síncrono?, ¿qué fallas?, ¿canales
  confiables? Sin eso no se puede decir si un algoritmo es correcto. Separar seguridad («nunca pasa algo malo») de vivacidad
  («alguna vez termina»).
- **Máquinas de estado y redes de Petri**: estados con nombre que diga qué significan; tabla de transiciones completa,
  incluido qué pasa con cada entrada inesperada. En Petri, el marcado después de cada disparo.
- **Archivos, árboles B y hashing**: dibujar la estructura después de **cada** operación, y contar accesos a disco.
- **Ruteo y direcciones IP**: la máscara en binario al menos una vez; la tabla de cada nodo en cada iteración.
- **Bases de datos**: el resultado sobre una instancia chica, y después la consulta.
- **Diseño o desarrollo**: dos opciones, el criterio que decide y qué se pierde. No hay una única respuesta: decilo.

## Verificar por otro camino
- **Simular**: un script corto que haga los eventos en orden y compare con la traza a mano.
- **Recorrer todas las intercalaciones** de un caso chico (2 procesos, pocas instrucciones). Que ande al ejecutarlo mil
  veces **no prueba** que no haya una condición de carrera.
- CRC, Hamming, máscaras: programarlos y probar también con errores en cada posición.
- Código: compilarlo y ejecutarlo con casos borde (vacío, uno, lleno). Si falta la herramienta, decir que no se ejecutó.
- Consultas SQL: correrlas en SQLite con datos que incluyan nulos y repetidos.

## Preguntas teóricas
Definición en una oración, mecanismo, ejemplo, limitación. Si es «compare», una tabla con criterios y una frase final que
diga **cuándo elegir cada uno**.
