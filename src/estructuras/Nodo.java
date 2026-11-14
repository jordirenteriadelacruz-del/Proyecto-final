package estructuras;

/**
 * Pieza básica de las estructuras enlazadas: guarda un dato
 * y una referencia al siguiente nodo.
 *
 * @param <T> tipo del dato que guarda
 */
public class Nodo<T> {
    private T dato;
    private Nodo<T> siguiente;

    public Nodo(T dato) {
        this.dato = dato;
        this.siguiente = null;
    }

    public T getDato() { return dato; }
    public Nodo<T> getSiguiente() { return siguiente; }
    public void setSiguiente(Nodo<T> siguiente) { this.siguiente = siguiente; }
}