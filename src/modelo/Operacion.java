package modelo;

import excepciones.CupoLlenoException;
import excepciones.HorarioConflictivoException;

/**
 * Clase abstracta de una operación que se puede deshacer y rehacer.
 * Cada subclase guarda el estado anterior necesario para revertirse.
 * Rehacer = volver a llamar a ejecutar().
 */
public abstract class Operacion {
    private final String descripcion;

    protected Operacion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() { return descripcion; }

    /** Aplica la operación. Devuelve un mensaje para mostrar. */
    public abstract String ejecutar() throws HorarioConflictivoException, CupoLlenoException;

    /** Revierte la operación. Devuelve un mensaje para mostrar. */
    public abstract String deshacer() throws HorarioConflictivoException, CupoLlenoException;
}