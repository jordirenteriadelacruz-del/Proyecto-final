package modelo;

import estructuras.MatrizHorario;
import excepciones.HorarioConflictivoException;

/**
 * Cambiar el horario (aula, día, hora, duración) de una materia.
 * Guarda el horario anterior y el nuevo para poder ir y volver.
 */
public class OperacionCambiarHorario extends Operacion {
    private final Materia materia;
    private final Aula aulaAnterior;   // null si la materia no tenía horario
    private final int diaAnt, horaAnt, durAnt;
    private final Aula aulaNueva;
    private final int diaNuevo, horaNueva, durNueva;

    public OperacionCambiarHorario(Materia materia,
                                   Aula aulaAnterior, int diaAnt, int horaAnt, int durAnt,
                                   Aula aulaNueva, int diaNuevo, int horaNueva, int durNueva) {
        super("Cambiar horario de " + materia.getCodigo());
        this.materia = materia;
        this.aulaAnterior = aulaAnterior;
        this.diaAnt = diaAnt;
        this.horaAnt = horaAnt;
        this.durAnt = durAnt;
        this.aulaNueva = aulaNueva;
        this.diaNuevo = diaNuevo;
        this.horaNueva = horaNueva;
        this.durNueva = durNueva;
    }

       @Override
    public String ejecutar() throws HorarioConflictivoException {
        mover(aulaAnterior, diaAnt, horaAnt, durAnt, aulaNueva, diaNuevo, horaNueva, durNueva);
        if (aulaNueva == null) {
            return "Horario liberado: " + materia.getCodigo() + " queda sin horario";
        }
        return "Horario de " + materia.getCodigo() + " ahora: " + aulaNueva.getNombre() + ", "
                + MatrizHorario.getNombreDia(diaNuevo) + " " + horaNueva + ":00 (" + durNueva + " h)";
    }
    
    @Override
    public String deshacer() throws HorarioConflictivoException {
        mover(aulaNueva, diaNuevo, horaNueva, durNueva, aulaAnterior, diaAnt, horaAnt, durAnt);
        if (aulaAnterior == null) {
            return "Horario deshecho: " + materia.getCodigo() + " vuelve a quedar sin horario";
        }
        return "Horario deshecho: " + materia.getCodigo() + " vuelve a " + aulaAnterior.getNombre() + ", "
                + MatrizHorario.getNombreDia(diaAnt) + " " + horaAnt + ":00 (" + durAnt + " h)";
    }

    /**
     * Libera el horario 'desde' y reserva el de 'hacia'. Si la reserva falla,
     * vuelve a reservar el 'desde' para no dejar el estado a medias.
     * Cualquiera de las dos aulas puede ser null.
     */
    private void mover(Aula desde, int dDia, int dHora, int dDur,
                       Aula hacia, int hDia, int hHora, int hDur) throws HorarioConflictivoException {
        if (desde != null) {
            desde.liberar(dDia, dHora, dDur);
        }
        if (hacia == null) {
            materia.limpiarHorario();
            return;
        }
        try {
            hacia.reservar(hDia, hHora, hDur);
        } catch (HorarioConflictivoException e) {
            if (desde != null) {
                desde.reservar(dDia, dHora, dDur);   // restaurar
            }
            throw e;
        }
        materia.asignarHorario(hacia, hDia, hHora, hDur);
    }
}