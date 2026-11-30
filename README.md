# Cumplimiento de rutas de picking con LCS

Actividad 1 de *Diseño avanzado de algoritmos*: tres algoritmos para la
subsecuencia común más larga (LCS), aplicados a comparar la **ruta de picking
planificada** con el **orden real** en que el preparador confirma las recogidas.

| Versión | Técnica | Tiempo | Memoria |
|---|---|---|---|
| A | Recursiva directa (sin memorización) | O(2^(m+n)) | O(m+n) |
| B | Divide y vencerás de Hirschberg | O(m·n) | O(m+n) |
| C | Programación dinámica tabular | O(m·n) | O(m·n) |

## Requisitos

- Java 17 o superior (JDK, con `javac`). No usa librerías externas.

## Ejecución

Windows:

```
ejecutar tests
ejecutar experimentos
ejecutar informe
```

Linux / macOS:

```
./ejecutar.sh tests
./ejecutar.sh experimentos
./ejecutar.sh informe
```

- `tests`: comprueba que las tres versiones son correctas.
- `experimentos`: mide tiempo de CPU y memoria de cada versión. Los resultados
  se guardan en `results/resultados.md` y `results/resultados.csv`.
- `informe`: informe de cumplimiento de ruta de un turno simulado. Con
  `informe plan.csv real.csv` analiza ficheros propios (una ubicación por línea).

## Estructura

```
src/picking/Lcs.java        las tres versiones del algoritmo
src/picking/Simulador.java  almacén simulado (ubicaciones, ruta en S, pedidos)
src/picking/Informe.java    informe de cumplimiento de ruta
src/picking/Medir.java      mide una versión en una JVM aparte
src/picking/Main.java       lanza todos los experimentos
test/picking/Tests.java     tests
results/                    resultados de los experimentos
```

Los datos son simulados (no son datos reales de ninguna empresa).
