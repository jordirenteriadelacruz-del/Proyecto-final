package excepciones;

/** Se lanza cuando el aula ya está reservada en ese día y hora. */
public class HorarioConflictivoException extends Exception {
    public HorarioConflictivoException(String mensaje) {
        super(mensaje);
    }
}