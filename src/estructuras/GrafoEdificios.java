package estructuras;

/**
 * Grafo no dirigido de edificios representado con una matriz de adyacencia
 * nativa int[N][N]. distancias[i][j] = metros entre el edificio i y el j.
 * Un 0 significa "no hay camino directo". Incluye el algoritmo de Dijkstra.
 */
public class GrafoEdificios {
    public static final int MAX_EDIFICIOS = 10;   // N fijo de la matriz
    private static final int INFINITO = Integer.MAX_VALUE;

    private final int[][] distancias = new int[MAX_EDIFICIOS][MAX_EDIFICIOS];
    private final String[] nombres = new String[MAX_EDIFICIOS];
    private int cantidad;   // edificios registrados hasta ahora

    /** Resultado de una búsqueda de ruta: edificios por los que pasa y metros de cada tramo. */
    public static class Ruta {
        private final String[] edificios;
        private final int[] tramos;     // tramos[i] = metros entre edificios[i] y edificios[i+1]
        private final int total;

        private Ruta(String[] edificios, int[] tramos, int total) {
            this.edificios = edificios;
            this.tramos = tramos;
            this.total = total;
        }

        public int getTotal() { return total; }

        /** Ejemplo: Ingenieria -> Cafeteria (150m) -> Rectoria (180m) */
        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder(edificios[0]);
            for (int i = 0; i < tramos.length; i++) {
                sb.append(" -> ").append(edificios[i + 1]).append(" (").append(tramos[i]).append("m)");
            }
            return sb.toString();
        }
    }

    /** Registra un edificio nuevo y devuelve su índice. */
    public int agregarEdificio(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del edificio no puede estar vacío");
        }
        if (cantidad >= MAX_EDIFICIOS) {
            throw new IllegalStateException("Ya se registraron los " + MAX_EDIFICIOS + " edificios máximos");
        }
        if (buscarIndice(nombre) != -1) {
            throw new IllegalArgumentException("Ya existe el edificio " + nombre);
        }
        nombres[cantidad] = nombre.trim();
        return cantidad++;
    }

    /** Devuelve el índice del edificio (sin distinguir mayúsculas) o -1 si no existe. */
    public int buscarIndice(String nombre) {
        if (nombre == null) return -1;
        for (int i = 0; i < cantidad; i++) {
            if (nombres[i].equalsIgnoreCase(nombre.trim())) {
                return i;
            }
        }
        return -1;
    }

    /** Conecta dos edificios en ambos sentidos (grafo no dirigido). */
    public void agregarConexion(String edificioA, String edificioB, int metros) {
        int a = buscarIndice(edificioA);
        int b = buscarIndice(edificioB);
        if (a == -1 || b == -1) {
            throw new IllegalArgumentException("Alguno de los edificios no existe");
        }
        if (a == b) {
            throw new IllegalArgumentException("Un edificio no se puede conectar consigo mismo");
        }
        if (metros <= 0) {
            throw new IllegalArgumentException("La distancia debe ser mayor que 0");
        }
        distancias[a][b] = metros;
        distancias[b][a] = metros;   // simetría
    }

    public void mostrarEdificios() {
        System.out.println("Edificios registrados:");
        for (int i = 0; i < cantidad; i++) {
            System.out.println(i + ": " + nombres[i]);
        }
    }

    public int getCantidad() { return cantidad; }

    /**
     * Dijkstra: calcula el camino más corto entre dos edificios.
     *
     * @return la ruta, o null si no hay camino entre ellos
     */
    public Ruta rutaMasCorta(String origen, String destino) {
        int o = buscarIndice(origen);
        int d = buscarIndice(destino);
        if (o == -1 || d == -1) {
            throw new IllegalArgumentException("El origen o el destino no existen");
        }

        int[] dist = new int[cantidad];          // mejor distancia conocida desde el origen
        int[] previo = new int[cantidad];        // de qué edificio venimos (para armar el camino)
        boolean[] visitado = new boolean[cantidad];
        for (int i = 0; i < cantidad; i++) {
            dist[i] = INFINITO;
            previo[i] = -1;
        }
        dist[o] = 0;

        for (int paso = 0; paso < cantidad; paso++) {
            // 1. Elegir el no visitado con menor distancia
            int u = -1;
            for (int i = 0; i < cantidad; i++) {
                if (!visitado[i] && dist[i] != INFINITO && (u == -1 || dist[i] < dist[u])) {
                    u = i;
                }
            }
            if (u == -1) break;        // los que quedan son inalcanzables
            visitado[u] = true;

            // 2. Relajar: ver si pasar por u mejora la distancia a sus vecinos
            for (int v = 0; v < cantidad; v++) {
                if (distancias[u][v] > 0 && !visitado[v] && dist[u] + distancias[u][v] < dist[v]) {
                    dist[v] = dist[u] + distancias[u][v];
                    previo[v] = u;
                }
            }
        }

        if (dist[d] == INFINITO) {
            return null;
        }

        // Reconstruir el camino de atrás hacia adelante
        int longitud = 1;
        for (int actual = d; actual != o; actual = previo[actual]) {
            longitud++;
        }
        String[] edificios = new String[longitud];
        int[] indices = new int[longitud];
        int pos = longitud - 1;
        for (int actual = d; actual != -1; actual = previo[actual]) {
            indices[pos] = actual;
            edificios[pos] = nombres[actual];
            pos--;
        }
        int[] tramos = new int[longitud - 1];
        for (int i = 0; i < tramos.length; i++) {
            tramos[i] = distancias[indices[i]][indices[i + 1]];
        }
        return new Ruta(edificios, tramos, dist[d]);
    }
}