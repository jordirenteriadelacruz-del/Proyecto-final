package estructuras;

import excepciones.HorarioConflictivoException;

/**
 * Disponibilidad horaria de un aula: matriz nativa boolean[7][24].
 * Filas = días (0 = Domingo ... 6 = Sábado), columnas = horas (0 a 23).
 * true = hora reservada, false = hora libre.
 */
public class MatrizHorario {
    public static final int DIAS = 7;
    public static final int HORAS = 24;
    private static final String[] NOMBRES_DIAS =
            {"Domingo", "Lunes", "Martes", "Miercoles", "Jueves", "Viernes", "Sabado"};

    private final boolean[][] ocupado = new boolean[DIAS][HORAS];

    /**
     * Reserva 'duracion' horas seguidas a partir de 'hora'.
     * Primero revisa que TODAS estén libres y solo entonces reserva,
     * así nunca queda una reserva a medias.
     */
    public void reservar(int dia, int hora, int duracion) throws HorarioConflictivoException {
        validarRango(dia, hora, duracion);
        for (int h = hora; h < hora + duracion; h++) {
            if (ocupado[dia][h]) {
                throw new HorarioConflictivoException(
                        NOMBRES_DIAS[dia] + " " + h + ":00 ya esta reservado");
            }
        }
        for (int h = hora; h < hora + duracion; h++) {
            ocupado[dia][h] = true;
        }
    }

    /** Libera 'duracion' horas seguidas a partir de 'hora'. */
    public void liberar(int dia, int hora, int duracion) {
        validarRango(dia, hora, duracion);
        for (int h = hora; h < hora + duracion; h++) {
            ocupado[dia][h] = false;
        }
    }

    /** True si esa hora está libre. */
    public boolean consultarDisponibilidad(int dia, int hora) {
        validarRango(dia, hora, 1);
        return !ocupado[dia][hora];
    }

    public static String getNombreDia(int dia) {
        if (dia < 0 || dia >= DIAS) {
            throw new IllegalArgumentException("El día debe estar entre 0 y 6");
        }
        return NOMBRES_DIAS[dia];
    }

    private void validarRango(int dia, int hora, int duracion) {
        if (dia < 0 || dia >= DIAS) {
            throw new IllegalArgumentException("El día debe estar entre 0 (Domingo) y 6 (Sábado)");
        }
        if (hora < 0 || hora >= HORAS) {
            throw new IllegalArgumentException("La hora debe estar entre 0 y 23");
        }
        if (duracion < 1 || hora + duracion > HORAS) {
            throw new IllegalArgumentException("La duración no es válida (debe terminar antes de las 24:00)");
        }
    }
}