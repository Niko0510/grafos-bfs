# Sistema de Gestión de Grafos - BFS (Breadth-First Search)

Este es un sistema interactivo desarrollado en **Java 11** que permite el diseño, manipulación y análisis de redes complejas mediante la **Teoría de Grafos**. La aplicación utiliza el algoritmo **BFS** para encontrar la ruta más corta entre dos nodos, garantizando un rendimiento de alta velocidad y una visualización dinámica.

[![Java Version](https://img.shields.io/badge/Java-11%2B-blue)](https://www.oracle.com/java/technologies/javase-jdk11-downloads.html)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

## 🚀 Características

*   **Gestión Dinámica de Grafos (CRUD):** Crear, mover, renombrar y eliminar nodos y aristas mediante eventos de ratón.
*   **Algoritmo BFS Optimizado:** Búsqueda del camino más corto con tiempos de respuesta inferiores a **10ms** para 1,000 nodos.
*   **Visualización Avanzada:**
    *   Resaltado de ruta óptima en color verde.
    *   Numeración secuencial de los pasos de la ruta.
    *   Animación paso a paso del recorrido.
*   **Ordenado Automático (Force-Directed Layout):** Algoritmo de física de fuerzas para organizar nodos amontonados automáticamente.
*   **Generador Aleatorio:** Creación masiva de redes ajustando cantidad de nodos y densidad de conexiones.
*   **Dashboard de Rendimiento:** Monitoreo en tiempo real de estadísticas (nodos, aristas) y tiempos de ejecución.
*   **Persistencia:** Guardar y cargar grafos en formato **JSON** (usando la librería Gson).

## 🛠️ Arquitectura y Diseño

El sistema aplica el patrón de diseño **MVC (Modelo-Vista-Controlador)** para garantizar un bajo acoplamiento y una alta cohesión:

*   **Model:** Clases `Node`, `Edge` y `Graph` que gestionan la integridad de la estructura de datos.
*   **View:** `MainFrame` y `GraphPanel` desarrollados con **Swing** para una interfaz fluida.
*   **Logic (Controller):** `GraphManager` (Fachada) y `BFSExecutor` que orquestan las operaciones y cálculos.

## 📋 Requisitos

*   **Java JDK 11** o superior.
*   **Maven** (para la gestión de dependencias).

## 🔧 Instalación y Ejecución

1.  Clona el repositorio:
    ```bash
    git clone https://github.com/Niko0510/grafos-bfs.git
    ```
2.  Navega al directorio del proyecto:
    ```bash
    cd grafos-bfs
    ```
3.  Compila el proyecto con Maven:
    ```bash
    mvn clean install
    ```
4.  Ejecuta la aplicación:
    ```bash
    mvn exec:java -Dexec.mainClass="com.mycompany.graph.view.MainFrame"
    ```

## 🖱️ Controles de Usuario

*   **Click Izquierdo (Vacío):** Crear un nuevo nodo.
*   **Click Izquierdo (Nodo A + Nodo B):** Crear una conexión (arista).
*   **Doble Click (Nodo):** Renombrar nodo (ej: "Servidor", "Router").
*   **Ctrl + Click Derecho (Arrastrar):** Mover nodo de posición.
*   **Click Derecho (Nodo):** Abrir menú contextual para eliminar.
*   **Dashboard (Panel Derecho):** Ingresar los números de nodo para ejecutar/animar el BFS.

## 📊 Rendimiento

El sistema utiliza una **Lista de Adyacencia** para representar el grafo, lo que optimiza la complejidad espacial y temporal.
*   **Complejidad BFS:** O(V + E).
*   **Benchmarking:** < 100ms para grafos densos de 1,000 nodos (Requerimiento No Funcional cumplido).
