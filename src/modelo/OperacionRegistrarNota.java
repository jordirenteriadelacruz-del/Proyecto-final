package modelo;

/** Registrar (o corregir) la nota de un estudiante. */
public class OperacionRegistrarNota extends Operacion {
    private final Estudiante estudiante;
    private final int semestre;
    private final String codigoMateria;
    private final double notaNueva;
    private Double notaAnterior;   // null = no tenía nota

    public OperacionRegistrarNota(Estudiante estudiante, int semestre, String codigoMateria, double notaNueva) {
        super("Registrar nota " + notaNueva + " de " + codigoMateria + " a " + estudiante.getNombre());
        this.estudiante = estudiante;
        this.semestre = semestre;
        this.codigoMateria = codigoMateria;
        this.notaNueva = notaNueva;
    }

    @Override
    public String ejecutar() {
        notaAnterior = estudiante.registrarNota(semestre, codigoMateria, notaNueva);
        return "Nota registrada: " + codigoMateria + " = " + notaNueva
                + " (semestre " + semestre + ", " + estudiante.getNombre() + ")";
    }

    @Override
    public String deshacer() {
        if (notaAnterior == null) {
            estudiante.eliminarNota(semestre, codigoMateria);
            return "Nota deshecha: se elimino " + codigoMateria + " del semestre " + semestre;
        }
        estudiante.registrarNota(semestre, codigoMateria, notaAnterior);
        return "Nota deshecha: " + codigoMateria + " vuelve a " + notaAnterior;
    }
}