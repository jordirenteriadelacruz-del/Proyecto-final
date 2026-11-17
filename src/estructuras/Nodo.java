package estructuras;

/**
 * Pieza básica de las estructuras enlazadas: guarda un dato
 * y una referencia al siguiente nodo.
 *
 * El dato es de tipo Object, así que un nodo puede guardar cualquier clase
 * (textos, estudiantes, operaciones...). Al sacarlo de la estructura se
 * convierte (cast) al tipo que corresponda.
 */
public class Nodo {
    private Object dato;
    private Nodo siguiente;

    public Nodo(Object dato) {
        this.dato = dato;
        this.siguiente = null;
    }

    public Object getDato() { return dato; }
    public Nodo getSiguiente() { return siguiente; }
    public void setSiguiente(Nodo siguiente) { this.siguiente = siguiente; }
}
