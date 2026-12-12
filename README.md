# GraphLab · Estructuras de datos

Aplicación de escritorio en Java 17 para visualizar grafos no dirigidos e interactuar con BFS, DFS y el algoritmo de Kruskal. No requiere dependencias de ejecución externas.

## Requisitos y ejecución

Se necesita JDK 17 o posterior y Maven 3.8 o posterior. Desde la carpeta del proyecto:

```bash
mvn clean package
java -cp target/classes com.proyectoedaii.Main
```

La aplicación tiene tres módulos en el menú lateral:

1. **Cargar CSV:** importa las aristas y muestra el grafo, la matriz de pesos y la lista de adyacencia.
2. **Recorridos DFS / BFS:** elige un vértice de inicio. BFS muestra el estado FIFO y una matriz de visitados por paso; DFS muestra sus eventos de descubrimiento/finalización y la relación de padres, tiempos y componentes. Los recorridos continúan por componentes desconectados en DFS; BFS indica qué vértices no alcanza desde el inicio.
3. **Kruskal:** ordena las aristas por peso, indica si cada una se acepta o se descarta y presenta la matriz ponderada del árbol o bosque de expansión resultante.

La representación del grafo se mantiene visible en todos los módulos. DFS y BFS usan la matriz/lista no ponderada; Kruskal muestra los pesos.

## Formato CSV

El archivo UTF-8 contiene una arista por línea, con dos o tres columnas. Se aceptan comas o punto y coma como separador, con encabezado opcional. Los nombres con separadores deben ir entre comillas dobles.

```csv
origen,destino,peso
A,B,4
A,C,2
B,C,1
C,D,7
```

También se aceptan nombres de encabezado como `source,target,weight`. El peso es un entero y, si se omite, se asigna `1`. El grafo se interpreta como no dirigido. Las aristas paralelas se conservan para Kruskal; en la matriz de pesos se representa la de menor peso. Los vértices aislados no se pueden inferir de un archivo de aristas y por eso no aparecen.

## Algoritmos

- **BFS (búsqueda en anchura):** utiliza una cola FIFO y marca cada vértice al encolarlo para no procesarlo dos veces.
- **DFS (búsqueda en profundidad):** utiliza una pila explícita; registra un reloj creciente al descubrir y finalizar cada vértice.
- **Kruskal:** procesa las aristas por peso ascendente y utiliza conjuntos disjuntos para evitar ciclos. En un grafo desconectado devuelve un bosque de expansión mínimo.
