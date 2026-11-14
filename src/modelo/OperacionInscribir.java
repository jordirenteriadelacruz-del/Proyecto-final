package modelo;

import excepciones.CupoLlenoException;

/** Inscribir a un estudiante en una materia. */
public class OperacionInscribir extends Operacion {
    private final Estudiante estudiante;
    private final Materia materia;
    private Estudiante promovido;   // quien subió de la cola al deshacer (si hubo)

    public OperacionInscribir(Estudiante estudiante, Materia materia) {
        super("Inscribir a " + estudiante.getNombre() + " en " + materia.getCodigo());
        this.estudiante = estudiante;
        this.materia = materia;
    }

    @Override
    public String ejecutar() throws CupoLlenoException {
        if (promovido != null) {   // al rehacer, se devuelve primero a quien había subido
            materia.revertirPromocion(promovido);
            promovido = null;
        }
        materia.agregarInscrito(estudiante);
        return "Inscripcion exitosa: " + estudiante.getNombre() + " en " + materia.getCodigo();
    }

    @Override
    public String deshacer() {
        promovido = materia.liberarCupo(estudiante);
        String mensaje = estudiante.getNombre() + " ya NO esta inscrito en " + materia.getCodigo();
        if (promovido != null) {
            mensaje += " (cupo asignado a " + promovido.getNombre() + ")";
        }
        return mensaje;
    }
}