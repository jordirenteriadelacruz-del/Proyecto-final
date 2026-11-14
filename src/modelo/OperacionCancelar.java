package modelo;

import excepciones.CupoLlenoException;

/** Cancelar la inscripción de un estudiante (el cupo pasa al primero de la cola). */
public class OperacionCancelar extends Operacion {
    private final Estudiante estudiante;
    private final Materia materia;
    private Estudiante promovido;   // quien subió de la cola al cancelar (si hubo)

    public OperacionCancelar(Estudiante estudiante, Materia materia) {
        super("Cancelar inscripcion de " + estudiante.getNombre() + " en " + materia.getCodigo());
        this.estudiante = estudiante;
        this.materia = materia;
    }

    @Override
    public String ejecutar() {
        promovido = materia.liberarCupo(estudiante);
        String mensaje = "Cancelacion exitosa. Cupo liberado.";
        if (promovido != null) {
            mensaje += "\nAsignando cupo a " + promovido.getNombre() + " (primer estudiante en cola)";
        }
        return mensaje;
    }

    @Override
    public String deshacer() throws CupoLlenoException {
        Estudiante devuelto = promovido;
        if (devuelto != null) {
            materia.revertirPromocion(devuelto);   // vuelve al frente de la cola
            promovido = null;
        }
        materia.agregarInscrito(estudiante);
        String mensaje = "Cancelacion deshecha: " + estudiante.getNombre()
                + " vuelve a estar inscrito en " + materia.getCodigo();
        if (devuelto != null) {
            mensaje += " (" + devuelto.getNombre() + " regresa a la cola de espera)";
        }
        return mensaje;
    }
}