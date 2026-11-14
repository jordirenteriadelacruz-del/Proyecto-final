package modelo;

import estructuras.Pila;

/**
 * Navegación entre reportes con dos pilas, como el atrás/adelante de un navegador.
 * atras guarda los reportes anteriores; adelante, los que se dejaron al retroceder.
 */
public class NavegadorReportes {
    private final Pila<String> atras = new Pila<>();
    private final Pila<String> adelante = new Pila<>();
    private String actual;

    /** Se llama cada vez que se genera un reporte nuevo. */
    public void visitar(String reporte) {
        if (actual != null) {
            atras.apilar(actual);   // el que se estaba viendo pasa al historial
        }
        actual = reporte;
        adelante.vaciar();          // al ir a algo nuevo, se pierde el "adelante"
    }

    public boolean hayAtras() { return !atras.estaVacia(); }

    public boolean hayAdelante() { return !adelante.estaVacia(); }

    public String getActual() { return actual; }

    /** Retrocede un reporte. El actual pasa a la pila de adelante. */
    public String irAtras() {
        if (!hayAtras()) {
            throw new IllegalStateException("No hay reportes anteriores");
        }
        adelante.apilar(actual);
        actual = atras.desapilar();
        return actual;
    }

    /** Avanza al reporte que se había dejado al retroceder. */
    public String irAdelante() {
        if (!hayAdelante()) {
            throw new IllegalStateException("No hay reportes siguientes");
        }
        atras.apilar(actual);
        actual = adelante.desapilar();
        return actual;
    }
}