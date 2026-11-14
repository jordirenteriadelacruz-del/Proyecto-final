package modelo;

import java.util.Map;

/** Dar de baja a un estudiante (se saca del HashMap; deshacer lo vuelve a poner). */
public class OperacionEliminarEstudiante extends Operacion {
    private final Map<String, Estudiante> indice;
    private final Estudiante estudiante;

    public OperacionEliminarEstudiante(Map<String, Estudiante> indice, Estudiante estudiante) {
        super("Eliminar estudiante " + estudiante.getNombre());
        this.indice = indice;
        this.estudiante = estudiante;
    }

    @Override
    public String ejecutar() {
        indice.remove(estudiante.getId());
        return "Estudiante eliminado: " + estudiante.getNombre();
    }

    @Override
    public String deshacer() {
        indice.put(estudiante.getId(), estudiante);
        return "Estudiante restaurado: " + estudiante.getNombre();
    }
}