package modelo;

import estructuras.ListaEnlazada;

/** Guarda el resultado de procesar un lote: una línea por solicitud y los totales. */
public class ResumenBatch {
    private final ListaEnlazada detalle = new ListaEnlazada();   // líneas de texto (String)
    private int exitosas;
    private int enEspera;
    private int fallidas;

    public void registrarExitosa(String linea) { exitosas++; detalle.agregar(linea); }
    public void registrarEnEspera(String linea) { enEspera++; detalle.agregar(linea); }
    public void registrarFallida(String linea) { fallidas++; detalle.agregar(linea); }

    public int getExitosas() { return exitosas; }
    public int getEnEspera() { return enEspera; }
    public int getFallidas() { return fallidas; }

    public void mostrar() {
        System.out.println("Procesando cola...");
        Object[] lineas = detalle.aArreglo();
        for (int i = 0; i < lineas.length; i++) {
            System.out.println(lineas[i]);
        }
        System.out.println("=== RESUMEN ===");
        System.out.println("Exitosas: " + exitosas);
        System.out.println("En espera (materia llena): " + enEspera);
        System.out.println("Fallidas: " + fallidas);
    }
}
