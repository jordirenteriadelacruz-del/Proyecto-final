package estructuras;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Cola (FIFO: el primero en entrar es el primero en salir) implementada
 * manualmente con nodos enlazados.
 * Se usa para la cola de espera de materias y el procesamiento por lotes.
 *
 * @param <T> tipo de los elementos
 */
public class Cola<T> implements Iterable<T> {
    private Nodo<T> frente;   // de aquí se saca
    private Nodo<T> fin;      // aquí se agrega
    private int tamano;

    /** Agrega un elemento al final de la cola. */
    public void encolar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        if (estaVacia()) {
            frente = nuevo;
        } else {
            fin.setSiguiente(nuevo);
        }
        fin = nuevo;
        tamano++;
    }

    /** Quita y devuelve el elemento del frente. */
    public T desencolar() {
        if (estaVacia()) {
            throw new IllegalStateException("La cola está vacía");
        }
        T dato = frente.getDato();
        frente = frente.getSiguiente();
        if (frente == null) {
            fin = null;   // la cola quedó vacía
        }
        tamano--;
        return dato;
    }

    /** Devuelve el elemento del frente sin quitarlo. */
    public T verFrente() {
        if (estaVacia()) {
            throw new IllegalStateException("La cola está vacía");
        }
        return frente.getDato();
    }

    /** Indica si el dato ya está en la cola. */
    public boolean contiene(T dato) {
        Nodo<T> actual = frente;
        while (actual != null) {
            if (actual.getDato().equals(dato)) {
                return true;
            }
            actual = actual.getSiguiente();
        }
        return false;
    }

    public boolean estaVacia() { return frente == null; }

    public int getTamano() { return tamano; }

    /** Recorre la cola desde el frente hasta el final. */
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Nodo<T> actual = frente;

            @Override
            public boolean hasNext() { return actual != null; }

            @Override
            public T next() {
                if (actual == null) {
                    throw new NoSuchElementException();
                }
                T dato = actual.getDato();
                actual = actual.getSiguiente();
                return dato;
            }
        };
    }
}