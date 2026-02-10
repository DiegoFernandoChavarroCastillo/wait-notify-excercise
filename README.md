# Laboratorio - Parte I: wait/notify en un programa multi-hilo

## Autor: Diego Fernando Chavarro Castillo 

En este proyecto implemente una solucion concurrente para encontrar numeros primos en un rango dado, permitiendo una pausa despues de 5 segundos y reanudar la ejecucion presionando enter.

## Diseño de Sincronización


La solucion que propuse se basa en una nueva clase `PauseController` que se encarga de coordinar la ejecucion de los hilos PrimeFinderThread desde el hilo principal Control.

### 1. Lock y Monitor
- **Lock**: Se utiliza el propio objeto `PauseController` como monitor. Todos los métodos clave (`checkandWait`, `pauseAll`, `resumeAll`, `waitforAllPaused`) están marcados como `synchronized`, lo que me garantiza que solo un hilo a la vez acceda al estado del controlador.

### 2. Condición de Sincronización
- Use un flag booleano `paused` para determinar si los hilos deben detenerse.
- Mantengo un contador `threadsWaiting` para saber cuántos hilos han alcanzado el estado de pausa con éxito.
- El hilo `Control` espera en la condición `threadsWaiting < totalThreads` para asegurar que todos los trabajadores se han detenido antes de mostrar los resultados.

### 3. Evitando el Busy-Waiting (Espera Activa)
- En lugar de usar un bucle vacío que consuma CPU revisando el flag, los hilos trabajadores invocan `wait()` dentro del método `checkandWait()`.
- Esto suspende la ejecución del hilo y libera el monitor, permitiendo que el sistema sea eficiente en términos de recursos.

### 4. Evitando Lost Wakeups
- Utilice `notifyAll()` en lugar de `notify()` para despertar a todos los hilos que están esperando en el monitor.
- La llamada a `wait()` se encuentra dentro de un bucle `while(paused)`, lo que protege al hilo contra "spurious wakeups" (despertares espurios) y asegura que la condición se vuelva a verificar antes de continuar.

### 5. Manejo de Terminación de Hilos
- Implemente el método `threadFinished()` para manejar el caso en que un hilo termina su rango de búsqueda antes de una pausa. Esto decrementa `totalThreads`, evitando que el hilo `Control` se quede bloqueado esperando a un hilo que ya ha finalizado su ejecución.

## Observaciones y Comentarios

- **Frecuencia de Verificación**: Para equilibrar el rendimiento y la capacidad de respuesta, los hilos verifican la pausa cada 10,000 iteraciones con el operador módulo (`i % 10000 == 0`). Con esto evito la sobrecarga constante de sincronización en cada número evaluado, lo que antes causaba una lentitud extrema en la impresión de resultados.
- **Interacción con el Usuario**: El hilo `Control` gestiona el tiempo de ejecución (cada 5 segundos), detiene los hilos, muestra el estado parcial (conteo de primos) y utiliza un `Scanner` para bloquear la ejecución hasta que se presione `ENTER`.
