package estructuras;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Pila (LIFO: el último en entrar es el primero en salir) implementada
 * manualmente con nodos enlazados.
 * Se usa para deshacer/rehacer y para la navegación entre reportes.
 *
 * @param <T> tipo de los elementos
 */
public class Pila<T> implements Iterable<T> {
    private Nodo<T> cima;
    private int tamano;

    /** Pone un elemento encima de la pila. */
    public void apilar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        nuevo.setSiguiente(cima);   // el nuevo apunta a la antigua cima
        cima = nuevo;               // y pasa a ser la nueva cima
        tamano++;
    }

    /** Quita y devuelve el elemento de la cima. */
    public T desapilar() {
        if (estaVacia()) {
            throw new IllegalStateException("La pila está vacía");
        }
        T dato = cima.getDato();
        cima = cima.getSiguiente();
        tamano--;
        return dato;
    }

    /** Devuelve el elemento de la cima sin quitarlo. */
    public T verCima() {
        if (estaVacia()) {
            throw new IllegalStateException("La pila está vacía");
        }
        return cima.getDato();
    }

    /** Elimina todos los elementos. */
    public void vaciar() {
        cima = null;
        tamano = 0;
    }

    public boolean estaVacia() { return cima == null; }

    public int getTamano() { return tamano; }

    /** Recorre la pila desde la cima hasta la base. */
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Nodo<T> actual = cima;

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