package excepciones;

/** Se lanza cuando no hay operaciones para rehacer. */
public class PilaRehacerVaciaException extends Exception {
    public PilaRehacerVaciaException(String mensaje) {
        super(mensaje);
    }
}