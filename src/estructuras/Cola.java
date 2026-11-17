package estructuras;

/**
 * Cola (FIFO: el primero en entrar es el primero en salir) implementada
 * manualmente con nodos enlazados.
 * Se usa para la cola de espera de materias y el procesamiento por lotes.
 */
public class Cola {
    private Nodo frente;   // de aquí se saca
    private Nodo fin;      // aquí se agrega
    private int tamano;

    /** Agrega un elemento al final de la cola. */
    public void encolar(Object dato) {
        Nodo nuevo = new Nodo(dato);
        if (estaVacia()) {
            frente = nuevo;
        } else {
            fin.setSiguiente(nuevo);
        }
        fin = nuevo;
        tamano++;
    }

    /** Quita y devuelve el elemento del frente. */
    public Object desencolar() {
        if (estaVacia()) {
            throw new IllegalStateException("La cola está vacía");
        }
        Object dato = frente.getDato();
        frente = frente.getSiguiente();
        if (frente == null) {
            fin = null;   // la cola quedó vacía
        }
        tamano--;
        return dato;
    }

    /** Devuelve el elemento del frente sin quitarlo. */
    public Object verFrente() {
        if (estaVacia()) {
            throw new IllegalStateException("La cola está vacía");
        }
        return frente.getDato();
    }

    /** Agrega un elemento al FRENTE de la cola (para devolver a quien fue promovido). */
    public void encolarAlFrente(Object dato) {
        Nodo nuevo = new Nodo(dato);
        nuevo.setSiguiente(frente);
        frente = nuevo;
        if (fin == null) {
            fin = nuevo;   // la cola estaba vacía
        }
        tamano++;
    }

    /** Elimina la primera aparición del dato. Devuelve true si lo encontró. */
    public boolean eliminar(Object dato) {
        Nodo actual = frente;
        Nodo anterior = null;
        while (actual != null) {
            if (actual.getDato().equals(dato)) {
                if (anterior == null) {
                    frente = actual.getSiguiente();
                } else {
                    anterior.setSiguiente(actual.getSiguiente());
                }
                if (actual == fin) {
                    fin = anterior;
                }
                tamano--;
                return true;
            }
            anterior = actual;
            actual = actual.getSiguiente();
        }
        return false;
    }

    /** Indica si el dato ya está en la cola. */
    public boolean contiene(Object dato) {
        Nodo actual = frente;
        while (actual != null) {
            if (actual.getDato().equals(dato)) {
                return true;
            }
            actual = actual.getSiguiente();
        }
        return false;
    }

    /** Copia los elementos a un arreglo nativo, desde el frente hasta el final. */
    public Object[] aArreglo() {
        Object[] copia = new Object[tamano];
        Nodo actual = frente;
        int i = 0;
        while (actual != null) {
            copia[i] = actual.getDato();
            i++;
            actual = actual.getSiguiente();
        }
        return copia;
    }

    public boolean estaVacia() { return frente == null; }

    public int getTamano() { return tamano; }
}
