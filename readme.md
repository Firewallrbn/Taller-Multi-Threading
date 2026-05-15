# Taller: Multi-threading en Java

## Integrantes
- **Nombre:** [Tu nombre aquí]
- **Curso:** Arquitectura de Computadores
- **Fecha:** Mayo 2026

---

## Objetivo
El objetivo de este taller es aprender los conceptos fundamentales de multi-threading en Java, implementando ejemplos prácticos para entender cómo manejar múltiples hilos en una aplicación Java.

---

## Pre-requisitos
- JDK 8 o superior instalado
- Maven (opcional, para gestión del proyecto)
- IDE recomendado: IntelliJ IDEA, Eclipse o VS Code

---

## Paso 1: Configuración del Proyecto

### Estructura del Proyecto
```
DYAS-Multi-threading/
├── pom.xml
├── readme.md
└── src/
    └── main/
        └── java/
            └── com/
                └── example/
                    └── multithreading/
                        ├── ThreadExample.java
                        ├── RunnableExample.java
                        ├── SynchronizedExample.java
                        ├── ExecutorServiceExample.java
                        ├── CallableExample.java
                        └── CustomThreadExample.java
```

### Configuración del `pom.xml`
```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.example</groupId>
    <artifactId>multi-threading</artifactId>
    <version>1.0-SNAPSHOT</version>

    <properties>
        <maven.compiler.source>1.8</maven.compiler.source>
        <maven.compiler.target>1.8</maven.compiler.target>
    </properties>
</project>
```

---

## Paso 2: Ejemplos de Multi-threading en Java

### 1. Creación de Hilos con `Thread`

**Concepto:** Se crea un hilo directamente con la clase `Thread`. La lógica se define dentro de un lambda `Runnable`.

**Archivo:** `ThreadExample.java`

```java
package com.example.multithreading;

public class ThreadExample {
    public static void main(String[] args) {
        Thread thread = new Thread(() -> {
            for (int i = 0; i < 5; i++) {
                System.out.println("Thread: " + i);
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });

        thread.start();
    }
}
```

**Puntos clave:**
- `thread.start()` inicia un nuevo hilo de ejecución
- `Thread.sleep(1000)` pausa el hilo por 1 segundo
- Cada iteración se ejecuta en un hilo separado del `main`

**Salida en terminal:**
```
$ java -cp out com.example.multithreading.ThreadExample
Thread: 0
Thread: 1
Thread: 2
Thread: 3
Thread: 4
```

---

### 2. Creación de Hilos con `Runnable`

**Concepto:** Se separa la **tarea** (`Runnable`) del **hilo** (`Thread`). Es más flexible porque permite implementar otras interfaces.

**Archivo:** `RunnableExample.java`

```java
package com.example.multithreading;

public class RunnableExample {
    public static void main(String[] args) {
        Runnable task = () -> {
            for (int i = 0; i < 5; i++) {
                System.out.println("Runnable: " + i);
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        };

        Thread thread = new Thread(task);
        thread.start();
    }
}
```

**Diferencia con Thread:**
- `Runnable` es una interfaz funcional que solo define `run()`
- Permite reutilizar la misma tarea en múltiples hilos
- No requiere extender `Thread`, dejando libre la herencia

**Salida en terminal:**
```
$ java -cp out com.example.multithreading.RunnableExample
Runnable: 0
Runnable: 1
Runnable: 2
Runnable: 3
Runnable: 4
```

---

### 3. Sincronización de Hilos

**Concepto:** Cuando múltiples hilos modifican la **misma variable**, se necesita `synchronized` para evitar **race conditions** (condiciones de carrera).

**Archivo:** `SynchronizedExample.java`

```java
package com.example.multithreading;

public class SynchronizedExample {
    private static int counter = 0;

    public static synchronized void increment() {
        counter++;
    }

    public static void main(String[] args) {
        Runnable task = () -> {
            for (int i = 0; i < 1000; i++) {
                increment();
            }
        };

        Thread thread1 = new Thread(task);
        Thread thread2 = new Thread(task);

        thread1.start();
        thread2.start();

        try {
            thread1.join();
            thread2.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("Counter: " + counter);
    }
}
```

**Puntos clave:**
- `synchronized` asegura que un solo hilo ejecute `increment()` a la vez
- `thread.join()` espera a que el hilo termine antes de continuar
- Sin `synchronized`, el resultado sería **menor a 2000** por race conditions
- Con `synchronized`, el resultado es **exactamente 2000**

**Salida en terminal:**
```
$ java -cp out com.example.multithreading.SynchronizedExample
Counter: 2000
```

---

### 4. Uso de `ExecutorService`

**Concepto:** En lugar de crear y destruir hilos manualmente, un `ExecutorService` gestiona un **pool** de hilos reutilizables.

**Archivo:** `ExecutorServiceExample.java`

```java
package com.example.multithreading;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ExecutorServiceExample {
    public static void main(String[] args) {
        ExecutorService executor = Executors.newFixedThreadPool(2);

        Runnable task1 = () -> {
            for (int i = 0; i < 5; i++) {
                System.out.println("Task 1: " + i);
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        };

        Runnable task2 = () -> {
            for (int i = 0; i < 5; i++) {
                System.out.println("Task 2: " + i);
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        };

        executor.submit(task1);
        executor.submit(task2);

        executor.shutdown();
    }
}
```

**Puntos clave:**
- `newFixedThreadPool(2)` crea un pool de exactamente 2 hilos
- `executor.submit()` envía tareas al pool
- `executor.shutdown()` cierra el pool cuando todas las tareas terminen
- Las tareas se ejecutan **en paralelo** (se intercalan en la salida)

**Salida en terminal:**
```
$ java -cp out com.example.multithreading.ExecutorServiceExample
Task 1: 0
Task 2: 0
Task 1: 1
Task 2: 1
Task 2: 2
Task 1: 2
Task 1: 3
Task 2: 3
Task 1: 4
Task 2: 4
```

---

### 5. Uso de `Callable` y `Future`

**Concepto:** `Callable` es como `Runnable` pero **retorna un valor**. `Future` representa el resultado que aún no está disponible.

**Archivo:** `CallableExample.java`

```java
package com.example.multithreading;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class CallableExample {
    public static void main(String[] args) {
        ExecutorService executor = Executors.newFixedThreadPool(2);

        Callable<Integer> task = () -> {
            int sum = 0;
            for (int i = 0; i < 5; i++) {
                sum += i;
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            return sum;
        };

        Future<Integer> future = executor.submit(task);

        try {
            Integer result = future.get();
            System.out.println("Sum: " + result);
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }

        executor.shutdown();
    }
}
```

**Puntos clave:**
- `Callable<Integer>` retorna un `Integer` (puede ser cualquier tipo)
- `Future<Integer>` es una promesa del resultado futuro
- `future.get()` **bloquea** hasta que la tarea termine y retorne
- Resultado: **10** (suma de 0+1+2+3+4)

**Salida en terminal:**
```
$ java -cp out com.example.multithreading.CallableExample
Sum: 10
```

---

## Paso 3: Ejemplo Propio - Sistema de Procesamiento de Pedidos

### Caso de Uso
Simulación de un sistema de e-commerce que procesa múltiples pedidos en paralelo usando un pool de hilos.

### Escenario
Una tienda online recibe 7 pedidos de diferentes productos. El sistema debe:
1. Verificar si hay stock disponible (recurso compartido)
2. Descontar el inventario de forma segura
3. Calcular el total de cada pedido
4. Generar un resumen final con ingresos totales

### Estrategia Seleccionada
- **`ExecutorService`** → Pool de 3 hilos para procesar pedidos concurrentemente
- **`Callable`** → Cada pedido retorna una confirmación con estado y total
- **`Future`** → Recoger los resultados de todos los pedidos
- **`synchronized`** → Proteger el inventario compartido de condiciones de carrera
- **`invokeAll`** → Enviar todos los pedidos y esperar sus resultados

### Código Completo

**Archivo:** `CustomThreadExample.java`

```java
package com.example.multithreading;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

// Clase que representa un producto en inventario
class Product {
    String name;
    double price;
    int stock;

    Product(String name, double price, int stock) {
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    @Override
    public String toString() {
        return name + " (stock: " + stock + ", $" + price + ")";
    }
}

// Clase que representa un pedido
class Order {
    int orderId;
    String productName;
    int quantity;

    Order(int orderId, String productName, int quantity) {
        this.orderId = orderId;
        this.productName = productName;
        this.quantity = quantity;
    }
}

// Clase que representa la confirmación de un pedido
class OrderConfirmation {
    int orderId;
    String status;
    double total;

    OrderConfirmation(int orderId, String status, double total) {
        this.orderId = orderId;
        this.status = status;
        this.total = total;
    }

    @Override
    public String toString() {
        return "Pedido #" + orderId + " | " + status + " | Total: $" + String.format("%.2f", total);
    }
}

public class CustomThreadExample {

    // Inventario compartido entre todos los hilos
    private static Map<String, Product> inventory = Map.of(
        "Laptop", new Product("Laptop", 1200.00, 5),
        "Mouse", new Product("Mouse", 25.00, 50),
        "Keyboard", new Product("Keyboard", 75.00, 30),
        "Monitor", new Product("Monitor", 400.00, 10),
        "Headphones", new Product("Headphones", 150.00, 20)
    );

    // Método sincronizado para procesar un pedido de forma segura
    public static synchronized OrderConfirmation processOrder(Order order) throws InterruptedException {
        Thread.sleep(1000); // Simula tiempo de procesamiento

        Product product = inventory.get(order.productName);

        if (product == null) {
            return new OrderConfirmation(order.orderId, "Producto no encontrado", 0.0);
        }

        if (product.stock >= order.quantity) {
            product.stock -= order.quantity;
            double total = product.price * order.quantity;
            return new OrderConfirmation(order.orderId, "PROCESADO", total);
        } else {
            return new OrderConfirmation(order.orderId, "Sin stock suficiente", 0.0);
        }
    }

    public static void main(String[] args) {
        // Lista de pedidos a procesar
        List<Order> orders = List.of(
            new Order(1, "Laptop", 2),
            new Order(2, "Mouse", 10),
            new Order(3, "Keyboard", 5),
            new Order(4, "Monitor", 3),
            new Order(5, "Headphones", 8),
            new Order(6, "Laptop", 4),
            new Order(7, "Mouse", 15)
        );

        // Pool de 3 hilos para procesamiento paralelo
        ExecutorService executor = Executors.newFixedThreadPool(3);

        // Convertir cada pedido en una tarea Callable
        List<Callable<OrderConfirmation>> tasks = new ArrayList<>();
        for (Order order : orders) {
            tasks.add(() -> processOrder(order));
        }

        System.out.println("=== Iniciando procesamiento de " + orders.size() + " pedidos ===\n");

        try {
            // Ejecutar todas las tareas en paralelo y esperar resultados
            List<Future<OrderConfirmation>> results = executor.invokeAll(tasks);
            double totalRevenue = 0;
            int processedCount = 0;

            for (Future<OrderConfirmation> future : results) {
                OrderConfirmation confirmation = future.get();
                System.out.println(confirmation);
                if (confirmation.status.equals("PROCESADO")) {
                    totalRevenue += confirmation.total;
                    processedCount++;
                }
            }

            System.out.println("\n=== Resumen ===");
            System.out.println("Pedidos procesados: " + processedCount + "/" + orders.size());
            System.out.println("Ingresos totales: $" + String.format("%.2f", totalRevenue));

        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        } finally {
            executor.shutdown();
        }

        System.out.println("\n=== Inventario Final ===");
        inventory.values().forEach(System.out::println);
    }
}
```

### Explicación del Código

| Componente | Función |
|---|---|
| `Product` | Representa un producto con nombre, precio y stock |
| `Order` | Representa un pedido con ID, producto y cantidad |
| `OrderConfirmation` | Resultado del procesamiento con estado y total |
| `inventory` | Mapa inmutable de productos (recurso compartido) |
| `processOrder()` | Método `synchronized` que verifica stock y descuenta inventario |
| `ExecutorService` | Pool de 3 hilos para procesamiento paralelo |
| `invokeAll()` | Envía todas las tareas y retorna `Future` de cada una |

### Por qué `synchronized` es necesario
Sin `synchronized`, dos hilos podrían leer el mismo stock al mismo tiempo y ambos decidir que hay suficiente, causando que el inventario quede negativo. Con `synchronized`, solo un hilo procesa un pedido a la vez.

### Escenario del Pedido #6
El Pedido #1 solicita 2 Laptops (stock inicial: 5). Quedan 3.
El Pedido #6 solicita 4 Laptops. Solo quedan 3 → **rechazado por stock insuficiente**.

### Salida en terminal
```
$ java -cp out com.example.multithreading.CustomThreadExample
=== Iniciando procesamiento de 7 pedidos ===

Pedido #1 | PROCESADO | Total: $2400.00
Pedido #2 | PROCESADO | Total: $250.00
Pedido #3 | PROCESADO | Total: $375.00
Pedido #4 | PROCESADO | Total: $1200.00
Pedido #5 | PROCESADO | Total: $1200.00
Pedido #6 | Sin stock suficiente | Total: $0.00
Pedido #7 | PROCESADO | Total: $375.00

=== Resumen ===
Pedidos procesados: 6/7
Ingresos totales: $5800.00

=== Inventario Final ===
Keyboard (stock: 25, $75.0)
Monitor (stock: 7, $400.0)
Mouse (stock: 25, $25.0)
Laptop (stock: 3, $1200.0)
Headphones (stock: 12, $150.0)
```

---

## Paso 4: Resumen y Conclusión

### Resumen del Taller
- Aprendimos a utilizar diversas estrategias de multi-threading en Java: `Thread`, `Runnable`, `synchronized`, `ExecutorService`, `Callable`, y `Future`.
- Implementamos ejemplos prácticos para entender cómo manejar y sincronizar múltiples hilos en una aplicación Java.
- Creamos un ejemplo propio de procesamiento de pedidos en paralelo que combina todos los conceptos aprendidos.

### Conclusión
El multi-threading es una poderosa herramienta para mejorar el rendimiento y la capacidad de respuesta de las aplicaciones. Las estrategias y técnicas exploradas en este taller son fundamentales para construir aplicaciones concurrentes y escalables.

---

## Guía de Ejecución

### Opción 1: Compilación manual con `javac`

```bash
# Compilar todos los archivos
javac -d out src/main/java/com/example/multithreading/*.java

# Ejecutar cada ejemplo
java -cp out com.example.multithreading.ThreadExample
java -cp out com.example.multithreading.RunnableExample
java -cp out com.example.multithreading.SynchronizedExample
java -cp out com.example.multithreading.ExecutorServiceExample
java -cp out com.example.multithreading.CallableExample
java -cp out com.example.multithreading.CustomThreadExample
```

### Opción 2: Usando Maven

```bash
# Compilar el proyecto
mvn compile

# Ejecutar un ejemplo específico
mvn exec:java -Dexec.mainClass="com.example.multithreading.ThreadExample"
mvn exec:java -Dexec.mainClass="com.example.multithreading.CustomThreadExample"
```

### Opción 3: Desde un IDE
1. Abrir el proyecto en IntelliJ IDEA / Eclipse / VS Code
2. Navegar a `src/main/java/com/example/multithreading/`
3. Click derecho en cualquier archivo → **Run**

---

## Tabla Resumen de Conceptos

| Concepto | ¿Para qué sirve? | ¿Retorna valor? |
|---|---|---|
| `Thread` | Crear un hilo de ejecución | No |
| `Runnable` | Definir una tarea ejecutable | No |
| `synchronized` | Proteger datos compartidos | - |
| `ExecutorService` | Gestionar pool de hilos | No |
| `Callable` + `Future` | Tarea con resultado | **Sí** |
