
### Escuela Colombiana de Ingeniería
### Arquitecturas de Software - ARSW
## Ejercicio Fórmula BBP - Parcial Practico


**Ejercicio Fórmula BBP**

La fórmula [BBP](https://en.wikipedia.org/wiki/Bailey%E2%80%93Borwein%E2%80%93Plouffe_formula) (Bailey–Borwein–Plouffe formula) es un algoritmo que permite calcular el enésimo dígito de PI en base 16, con la particularidad de no necesitar calcular nos n-1 dígitos anteriores. Esta característica permite convertir el problema de calcular un número masivo de dígitos de PI (en base 16) a uno [vergonzosamente paralelo](https://en.wikipedia.org/wiki/Embarrassingly_parallel). En este repositorio encontrará la implementación, junto con un conjunto de pruebas. 

Para este ejercicio se quiere calcular, en el menor tiempo posible, y en una sola máquina (aprovechando las características multi-core de la mismas) al menos el primer millón de dígitos de PI (en base 16). Para esto

1. Cree una clase de tipo Thread que represente el ciclo de vida de un hilo que calcule una parte de los dígitos requeridos.
2. Haga que la función PiDigits.getDigits() reciba como parámetro adicional un valor N, correspondiente al número de hilos entre los que se va a paralelizar la solución. Haga que dicha función espere hasta que los N hilos terminen de resolver el problema para combinar las respuestas y entonces retornar el resultado. Para esto, puede utilizar el método Join() del API de concurrencia de Java.
3. Ajuste la implementación para que cada 5 segundos los hilos se detengan e impriman el número de digitos que han procesado y una vez se presione la tecla enter que los hilos continúen su proceso.

## Descripción de la solución

1. **Clase de tipo Thread (punto 1)**
	- Se creó la clase `PiDigitThread` (paquete `edu.eci.arsw.math`), que extiende `Thread` y representa el ciclo de vida de un hilo encargado de calcular un segmento de los dígitos de π.
	- Cada instancia recibe un `start` y un `count`, calculando esa porción de dígitos y almacenando el resultado en un arreglo interno.

2. **Paralelización de `PiDigits.getDigits` (punto 2)**
	- Se agregó un método sobrecargado `PiDigits.getDigits(int start, int count, int nThreads)` que divide el rango total en N segmentos y crea N instancias de `PiDigitThread`.
	- El método arranca todos los hilos, hace `join()` sobre cada uno y luego combina los resultados parciales en un único arreglo de bytes que es retornado.
	- La clase `Main` usa esta versión paralela, tomando `nThreads` de `Runtime.getRuntime().availableProcessors()` para aprovechar los núcleos disponibles.

3. **Pausa periódica y reporte de progreso (punto 3)**
	- Se introdujo la clase `ExecutionControl`, que maneja un estado global de pausa/reanudación para todos los hilos de cálculo.
	- `PiDigitThread` va incrementando un contador `digitsProcessed` a medida que calcula sus dígitos, de manera que se pueda consultar su avance en cualquier momento.
	- En `PiDigits.getDigits(start, count, nThreads)` se ejecuta un ciclo de control que, cada 5 segundos:
	  - Solicita pausar la ejecución de los hilos.
	  - Imprime por consola cuántos dígitos ha procesado cada hilo.
	  - Solicita al usuario presionar la tecla Enter para continuar.
	  - Reanuda la ejecución de todos los hilos hasta el siguiente corte o hasta que terminen.

Con esta arquitectura se cumple el requerimiento de calcular un gran número de dígitos de π en base 16 de forma paralela, aprovechando múltiples núcleos de la máquina, y permitiendo monitorear el progreso periódico de cada hilo.