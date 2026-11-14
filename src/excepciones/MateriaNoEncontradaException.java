package excepciones;

/** Se lanza cuando no existe una materia con el código buscado. */
public class MateriaNoEncontradaException extends Exception {
    public MateriaNoEncontradaException(String mensaje) {
        super(mensaje);
    }
}