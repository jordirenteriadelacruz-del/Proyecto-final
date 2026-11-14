package modelo;

import estructuras.MatrizHorario;
import excepciones.HorarioConflictivoException;

/** Aula con nombre, capacidad y su propia matriz de horarios. */
public class Aula {
    private final String nombre;
    private final int capacidad;
    private final MatrizHorario horario = new MatrizHorario();

    public Aula(String nombre, int capacidad) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del aula no puede estar vacío");
        }
        if (capacidad <= 0) {
            throw new IllegalArgumentException("La capacidad debe ser mayor que 0");
        }
        this.nombre = nombre.trim();
        this.capacidad = capacidad;
    }

    public String getNombre() { return nombre; }
    public int getCapacidad() { return capacidad; }

    // El aula delega en su matriz (la matriz queda encapsulada)
    public void reservar(int dia, int hora, int duracion) throws HorarioConflictivoException {
        horario.reservar(dia, hora, duracion);
    }

    public void liberar(int dia, int hora, int duracion) {
        horario.liberar(dia, hora, duracion);
    }

    public boolean consultarDisponibilidad(int dia, int hora) {
        return horario.consultarDisponibilidad(dia, hora);
    }

    @Override
    public String toString() {
        return "Aula " + nombre + " (capacidad: " + capacidad + ")";
    }
}