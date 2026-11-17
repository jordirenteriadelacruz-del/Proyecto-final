package estructuras;

/**
 * Lista enlazada simple implementada manualmente.
 * Se usa para los pre-requisitos, los inscritos y el historial de materias.
 */
public class ListaEnlazada {
    private Nodo cabeza;   // primer nodo
    private Nodo ultimo;   // último nodo (agregar al final es O(1))
    private int tamano;

    /** Agrega un elemento al final de la lista. */
    public void agregar(Object dato) {
        Nodo nuevo = new Nodo(dato);
        if (cabeza == null) {
            cabeza = nuevo;
            ultimo = nuevo;
        } else {
            ultimo.setSiguiente(nuevo);
            ultimo = nuevo;
        }
        tamano++;
    }

    /** Elimina la primera aparición del dato. Devuelve true si lo encontró. */
    public boolean eliminar(Object dato) {
        Nodo actual = cabeza;
        Nodo anterior = null;
        while (actual != null) {
            if (actual.getDato().equals(dato)) {
                if (anterior == null) {
                    cabeza = actual.getSiguiente();      // era el primero
                } else {
                    anterior.setSiguiente(actual.getSiguiente());
                }
                if (actual == ultimo) {
                    ultimo = anterior;                    // era el último
                }
                tamano--;
                return true;
            }
            anterior = actual;
            actual = actual.getSiguiente();
        }
        return false;
    }

    /** Indica si el dato está en la lista. */
    public boolean contiene(Object dato) {
        Nodo actual = cabeza;
        while (actual != null) {
            if (actual.getDato().equals(dato)) {
                return true;
            }
            actual = actual.getSiguiente();
        }
        return false;
    }

    /** Devuelve el elemento en la posición indicada (empieza en 0). */
    public Object obtener(int indice) {
        if (indice < 0 || indice >= tamano) {
            throw new IndexOutOfBoundsException("Índice fuera de rango: " + indice);
        }
        Nodo actual = cabeza;
        for (int i = 0; i < indice; i++) {
            actual = actual.getSiguiente();
        }
        return actual.getDato();
    }

    /**
     * Copia los elementos a un arreglo nativo, en el orden de la lista.
     * Sirve para recorrer la lista con un for normal.
     */
    public Object[] aArreglo() {
        Object[] copia = new Object[tamano];
        Nodo actual = cabeza;
        int i = 0;
        while (actual != null) {
            copia[i] = actual.getDato();
            i++;
            actual = actual.getSiguiente();
        }
        return copia;
    }

    public int getTamano() { return tamano; }

    public boolean estaVacia() { return tamano == 0; }
}
