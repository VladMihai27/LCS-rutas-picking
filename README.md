# Cumplimiento de rutas de picking con LCS

Actividad 1 de *Diseño avanzado de algoritmos*: tres algoritmos para la
subsecuencia común más larga (LCS), aplicados a comparar la **ruta de picking
planificada** con el **orden real** en que el preparador confirma las recogidas.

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
