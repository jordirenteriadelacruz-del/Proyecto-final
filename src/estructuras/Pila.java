package estructuras;

/**
 * Pila (LIFO: el último en entrar es el primero en salir) implementada
 * manualmente con nodos enlazados.
 * Se usa para deshacer/rehacer y para la navegación entre reportes.
 */
public class Pila {
    private Nodo cima;
    private int tamano;

    /** Pone un elemento encima de la pila. */
    public void apilar(Object dato) {
        Nodo nuevo = new Nodo(dato);
        nuevo.setSiguiente(cima);   // el nuevo apunta a la antigua cima
        cima = nuevo;               // y pasa a ser la nueva cima
        tamano++;
    }

    /** Quita y devuelve el elemento de la cima. */
    public Object desapilar() {
        if (estaVacia()) {
            throw new IllegalStateException("La pila está vacía");
        }
        Object dato = cima.getDato();
        cima = cima.getSiguiente();
        tamano--;
        return dato;
    }

    /** Devuelve el elemento de la cima sin quitarlo. */
    public Object verCima() {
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

    /** Copia los elementos a un arreglo nativo, desde la cima hasta la base. */
    public Object[] aArreglo() {
        Object[] copia = new Object[tamano];
        Nodo actual = cima;
        int i = 0;
        while (actual != null) {
            copia[i] = actual.getDato();
            i++;
            actual = actual.getSiguiente();
        }
        return copia;
    }

    public boolean estaVacia() { return cima == null; }

    public int getTamano() { return tamano; }
}
