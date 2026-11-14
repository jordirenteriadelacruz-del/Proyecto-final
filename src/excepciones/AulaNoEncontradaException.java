package excepciones;

/** Se lanza cuando no existe un aula con el nombre buscado. */
public class AulaNoEncontradaException extends Exception {
    public AulaNoEncontradaException(String mensaje) {
        super(mensaje);
    }
}
