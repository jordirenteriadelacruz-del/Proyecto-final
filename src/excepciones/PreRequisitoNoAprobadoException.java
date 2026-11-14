package excepciones;

/** Se lanza cuando el estudiante no aprobó un pre-requisito de la materia. */
public class PreRequisitoNoAprobadoException extends Exception {
    public PreRequisitoNoAprobadoException(String mensaje) {
        super(mensaje);
    }
}