package excepciones;

/** Se lanza al intentar sacar a alguien de una cola vacía. */
public class ColaDeEsperaVaciaException extends Exception {
    public ColaDeEsperaVaciaException(String mensaje) {
        super(mensaje);
    }
}