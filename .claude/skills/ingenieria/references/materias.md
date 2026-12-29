# Perfil de cada materia

Ingeniería en Computación, UNLP. Armado con el [plan 2024](https://ic.info.unlp.edu.ar/plan-de-estudio-2024/) y los programas
que enlaza esa página y la del [plan 2011](https://ic.info.unlp.edu.ar/plan-de-estudio-2011/), consultados en diciembre de 2026.
Los programas cambian: si el material de la cátedra dice otra cosa, manda el material. Antes de armar algo grande, bajá el
programa de la materia desde esas páginas.

**Enfoque**: **C** ciencias, **I** informática, **C+I** según el ejercicio.
**Correlativa**: la del plan 2024. Es el primer lugar donde buscar el hueco cuando algo no sale.
Lo marcado con † no se confirmó con un programa: no hay uno de Matemática D publicado en esas páginas, y sale del uso que le da Señales.

## Primer año
| Materia | Enf. | Correlativa | Qué tiene | Cómo verificar |
|---|---|---|---|---|
| Matemática A | C | Nivelación | Funciones, límites, derivadas, valor medio | SymPy |
| Programación I | I | Introd. a la Informática | Pascal, modularización, registros, vectores, listas | Compilar con Free Pascal, casos borde |
| Fundamentos de Arquitectura | C+I | Introd. a la Informática | Representación de datos, lógica digital, assembler | Tablas completas; convertir ida y vuelta |
| Matemática B | C | Matemática A | Integrales, EDO de primer orden, integrales múltiples | SymPy, integración numérica |
| Programación II | I | Programación I | Recursión y árboles, objetos, concurrencia | Compilar, casos borde |
| Física I | C | Matemática A | Mecánica, Newton, conservación | Unidades, energía antes y después |

## Segundo año
| Materia | Enf. | Correlativa | Qué tiene | Cómo verificar |
|---|---|---|---|---|
| Matemática C | C | Matemática B | Álgebra lineal, autovalores, EDO de segundo orden y sistemas, series, Fourier inicial, errores numéricos | SymPy, NumPy |
| Programación III | I | Programación II | Árboles, heap, grafos, tiempo de ejecución | Compilar; contar operaciones con n creciente |
| Arquitectura de Computadoras | I | Fundamentos de Arq. | Assembler, interrupciones, E/S, DMA, pipeline, caché | Simulador de la cátedra; contar ciclos con un script |
| Taller de Lenguajes I | I | Programación II | C: punteros, memoria dinámica, archivos | Compilar con avisos activados y `-fsanitize=address` |
| Matemática D | C | Matemática C | Variable compleja, series, residuos, Fourier† | SymPy; integral de contorno numérica |
| Física II | C | Mate B, Física I | Coulomb, Gauss, potencial, capacidad, magnetismo, Faraday, Maxwell | Unidades, caso límite, suma numérica de cargas |
| Conceptos de Sistemas Operativos | I | Prog. II, Arquitectura | Procesos, planificación, memoria, E/S, archivos | Simular planificador y reemplazo de páginas |
| Taller de Lenguajes II | I | Taller de Leng. I | Java, objetos, interfaces, BD | Compilar y probar |

## Tercer año
| Materia | Enf. | Correlativa | Qué tiene | Cómo verificar |
|---|---|---|---|---|
| Probabilidades y Estadística | C | Matemática B | Variables aleatorias, distribuciones, estimación, intervalos, tests, regresión | Monte Carlo, `scipy.stats` |
| Electrotecnia y Electrónica | C | Mate C, Física II | Continua, Thevenin, fasores, trifásica, transitorios, resonancia | Balance de potencia, `numpy.linalg`, respuesta temporal numérica |
| Conceptos de Bases de Datos | I | Programación II | **Archivos**, merge, corte de control, árboles B, B+ y B*, hashing. No es SQL | Programar el árbol o la tabla y comparar cada paso |
| Introducción al Diseño Lógico | C+I | Arquitectura | Karnaugh, combinatorios, secuenciales, Mealy y Moore, VHDL | Tabla de verdad completa; simular la máquina de estados |
| Introd. al Procesamiento de Señales | C | Matemática D | Señales, sistemas lineales, convolución, Fourier, FFT, muestreo, filtros | NumPy, Octave |
| Taller de Arquitectura | I | Diseño Lógico | VHDL, FPGA, bancos de prueba | Simular con el banco de prueba |
| Ingeniería de Software | I | Programación II | Procesos, requerimientos, diseño, pruebas, gestión, riesgo | Contra la teoría y la consigna |
| Redes de Datos 1 | **C+I** | Sist. Operativos | **Solo nivel físico y de enlace**: transmisión, modulación, multiplexación, errores, control de flujo, LAN, inalámbricas | Programar CRC; simular tramas; rehacer dB en vatios |

## Cuarto año
| Materia | Enf. | Correlativa | Qué tiene | Cómo verificar |
|---|---|---|---|---|
| Concurrencia y Paralelismo | I | Taller II, Sist. Operativos | Semáforos, monitores, mensajes (PMA, PMS), RPC y rendezvous, ADA | Recorrer intercalaciones de un caso chico |
| Instrumentación y Control | C+I | Electrotecnia, Señales | Sensores, acondicionamiento, ADC, PLC (ladder), lazo cerrado, Routh, Bode, Nyquist, PID | Polos con NumPy; respuesta al escalón; tabla de estados del PLC |
| Circuitos Digitales y Microcontroladores | I | Taller de Arq. | Periféricos, temporizadores, PWM, UART/I2C/SPI, máquinas de estado, foreground/background | Cuentas de temporizador ida y vuelta; simular la máquina |
| Economía y Emprendedorismo | C+I | Matemática C | Emprendimientos, marketing, costos, factibilidad | Rehacer el flujo de fondos |
| Redes de Datos II | I | Redes 1 | IP v4 y v6, subnetting, ruteo (RIP, OSPF, BGP), TCP, UDP, QUIC, DNS, HTTP, TLS, VPN | `ipaddress` de Python; simular Dijkstra y vector distancia |
| Sistemas de Tiempo Real | C+I | Ing. de Software, Concurrencia | Arquitectura, interrupciones, planificación, **redes de Petri**, FreeRTOS | Simular hasta el hiperperíodo; recorrer marcados |
| Taller de Proyecto I y II | I | Ing. de Software | Proyecto de hardware y software | Pruebas del sistema |
| Bases de Datos | I | Conceptos de BD | Modelo ER, normalización, álgebra relacional, SQL | SQLite con nulos y repetidos |

## Quinto año
| Materia | Enf. | Correlativa | Qué tiene | Cómo verificar |
|---|---|---|---|---|
| Sistemas Distribuidos y Paralelos | **C+I** | Concurrencia | **Cómputo paralelo**: localidad de caché, descomposición, Pthreads, OpenMP, MPI, híbridos, CUDA, speedup, eficiencia, Amdahl, Gustafson, isoeficiencia | Comparar la salida paralela con la secuencial; medir varias veces |
| Introd. a la Programación Cuántica | C+I | Arquitectura, Ing. de Software | Complejos, notación de Dirac, qubits, compuertas, producto tensorial, teleportación | Matrices en NumPy |
| Arquitectura de Computadoras Cuánticas | C+I | Taller de Proyecto I | Sin programa consultado | Matrices en NumPy |

## Atención con
- **Sistemas Distribuidos y Paralelos** no es la materia de relojes lógicos, consenso y quórum de otras carreras. Si aparecen
  esos temas (optativas, otras facultades), el enfoque informática también los cubre.
- **Redes 1** se apoya en Señales y en logaritmos más de lo que sugiere su correlativa: decibeles, Fourier, Nyquist, Shannon.
- **Conceptos de Bases de Datos** es de estructuras en disco; el modelado y SQL están en Bases de Datos.
- **Dónde está cada repaso**: valor medio en Mate A; integrales en Mate B; matrices, autovalores y EDO en Mate C; complejos
  en Mate D.

## Cadenas para encontrar el hueco
- Mate B → C → D → Señales → Instrumentación y Control. También: Señales → Redes 1.
- Física II + Mate C → Electrotecnia → Instrumentación y Control.
- Fundamentos → Arquitectura → Diseño Lógico → Taller de Arquitectura → Microcontroladores.
- Arquitectura (caché) + Concurrencia → Sistemas Distribuidos y Paralelos.
- Sistemas Operativos → Concurrencia → Tiempo Real.

Si algo no sale, buscá **un eslabón antes**.
