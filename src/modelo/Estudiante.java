package modelo;

import estructuras.ListaEnlazada;
import java.util.Locale;

/**
 * Estudiante: hereda de Persona. Guarda sus notas en matrices nativas
 * de 10 semestres x 20 materias.
 */
public class Estudiante extends Persona {
    public static final int MAX_SEMESTRES = 10;
    public static final int MAX_MATERIAS = 20;
    public static final double NOTA_APROBATORIA = 3.0;   // menor a 3.0 = reprobada

    private int semestre;
    private final Double[][] notas = new Double[MAX_SEMESTRES][MAX_MATERIAS];       // null = sin nota
    private final String[][] codigos = new String[MAX_SEMESTRES][MAX_MATERIAS];     // código de cada nota
    private final ListaEnlazada historialMaterias = new ListaEnlazada();            // códigos (String) de materias cursadas

    public Estudiante(String id, String nombre, String email, int semestre) {
        super(id, nombre, email);
        validarSemestre(semestre);
        this.semestre = semestre;
    }

    /** Sobrecarga: si no se indica semestre, empieza en el 1. */
    public Estudiante(String id, String nombre, String email) {
        this(id, nombre, email, 1);
    }

    public int getSemestre() { return semestre; }

    public void setSemestre(int semestre) {
        validarSemestre(semestre);
        this.semestre = semestre;
    }

    /** Lista enlazada con los códigos (String) de las materias cursadas. */
    public ListaEnlazada getHistorialMaterias() { return historialMaterias; }

    // ---------------------- NOTAS ----------------------

    /**
     * Registra (o corrige) la nota de una materia en un semestre.
     *
     * @return la nota anterior, o null si no había (sirve para deshacer)
     */
    public Double registrarNota(int semestre, String codigoMateria, double nota) {
        validarSemestre(semestre);
        if (nota < 0.0 || nota > 5.0) {
            throw new IllegalArgumentException("La nota debe estar entre 0.0 y 5.0");
        }
        int fila = semestre - 1;
        int col = buscarColumna(fila, codigoMateria);
        Double anterior = null;

        if (col == -1) {                       // materia nueva en este semestre
            col = primeraColumnaLibre(fila);
            if (col == -1) {
                throw new IllegalStateException("El semestre ya tiene " + MAX_MATERIAS + " materias");
            }
            codigos[fila][col] = codigoMateria;
        } else {                               // ya existía: se corrige
            anterior = notas[fila][col];
        }
        notas[fila][col] = nota;

        if (!historialMaterias.contiene(codigoMateria)) {
            historialMaterias.agregar(codigoMateria);
        }
        return anterior;
    }

    /** Borra la nota de una materia en un semestre (sirve para deshacer). */
    public void eliminarNota(int semestre, String codigoMateria) {
        validarSemestre(semestre);
        int fila = semestre - 1;
        int col = buscarColumna(fila, codigoMateria);
        if (col != -1) {
            notas[fila][col] = null;
            codigos[fila][col] = null;
            if (!tieneNota(codigoMateria)) {   // ya no aparece en ningún semestre
                historialMaterias.eliminar(codigoMateria);
            }
        }
    }

    /** Promedio de un semestre. Devuelve 0.0 si no tiene notas. */
    public double promedioSemestre(int semestre) {
        validarSemestre(semestre);
        double suma = 0;
        int cantidad = 0;
        for (int c = 0; c < MAX_MATERIAS; c++) {
            Double nota = notas[semestre - 1][c];
            if (nota != null) {
                suma += nota;
                cantidad++;
            }
        }
        return cantidad == 0 ? 0.0 : suma / cantidad;
    }

    /** Promedio de todas las notas de todos los semestres. */
    public double promedioAcumulado() {
        double suma = 0;
        int cantidad = 0;
        for (int f = 0; f < MAX_SEMESTRES; f++) {
            for (int c = 0; c < MAX_MATERIAS; c++) {
                if (notas[f][c] != null) {
                    suma += notas[f][c];
                    cantidad++;
                }
            }
        }
        return cantidad == 0 ? 0.0 : suma / cantidad;
    }

    /** Lista de materias reprobadas (nota menor a 3.0). Cada elemento es un texto (String). */
    public ListaEnlazada materiasReprobadas() {
        ListaEnlazada reprobadas = new ListaEnlazada();
        for (int f = 0; f < MAX_SEMESTRES; f++) {
            for (int c = 0; c < MAX_MATERIAS; c++) {
                if (notas[f][c] != null && notas[f][c] < NOTA_APROBATORIA) {
                    reprobadas.agregar("Semestre " + (f + 1) + " - " + codigos[f][c]
                            + ": " + notas[f][c]);
                }
            }
        }
        return reprobadas;
    }

    public int contarAprobadas() { return contarNotas(true); }

    public int contarReprobadas() { return contarNotas(false); }

    /** True si aprobó la materia en algún semestre (sirve para los pre-requisitos). */
    public boolean aprobo(String codigoMateria) {
        for (int f = 0; f < MAX_SEMESTRES; f++) {
            int col = buscarColumna(f, codigoMateria);
            if (col != -1 && notas[f][col] != null && notas[f][col] >= NOTA_APROBATORIA) {
                return true;
            }
        }
        return false;
    }

    /** True si la materia tiene nota en cualquier semestre. */
    public boolean tieneNota(String codigoMateria) {
        for (int f = 0; f < MAX_SEMESTRES; f++) {
            int col = buscarColumna(f, codigoMateria);
            if (col != -1 && notas[f][col] != null) {
                return true;
            }
        }
        return false;
    }

    /** Acceso de solo lectura a una celda (para armar el reporte). */
    public Double getNotaEn(int semestre, int columna) { return notas[semestre - 1][columna]; }

    public String getCodigoEn(int semestre, int columna) { return codigos[semestre - 1][columna]; }

    // ---------------------- POLIMORFISMO ----------------------

    /** Sobrescribe el método abstracto de Persona. */
    @Override
    public void mostrarInformacion() {
        System.out.println("ID: " + getId());
        System.out.println("Nombre: " + getNombre());
        System.out.println("Email: " + getEmail());
        System.out.println("Semestre: " + semestre);
        if (historialMaterias.estaVacia()) {
            System.out.println("Promedio acumulado: 0.0 (sin notas aun)");
        } else {
            System.out.println("Promedio acumulado: "
                    + String.format(Locale.US, "%.2f", promedioAcumulado()));
        }
    }

    // ---------------------- AUXILIARES PRIVADOS ----------------------

    private int buscarColumna(int fila, String codigoMateria) {
        for (int c = 0; c < MAX_MATERIAS; c++) {
            if (codigos[fila][c] != null && codigos[fila][c].equals(codigoMateria)) {
                return c;
            }
        }
        return -1;
    }

    private int primeraColumnaLibre(int fila) {
        for (int c = 0; c < MAX_MATERIAS; c++) {
            if (codigos[fila][c] == null) {
                return c;
            }
        }
        return -1;
    }

    private int contarNotas(boolean aprobadas) {
        int total = 0;
        for (int f = 0; f < MAX_SEMESTRES; f++) {
            for (int c = 0; c < MAX_MATERIAS; c++) {
                if (notas[f][c] != null && (notas[f][c] >= NOTA_APROBATORIA) == aprobadas) {
                    total++;
                }
            }
        }
        return total;
    }

    private static void validarSemestre(int semestre) {
        if (semestre < 1 || semestre > MAX_SEMESTRES) {
            throw new IllegalArgumentException("El semestre debe estar entre 1 y " + MAX_SEMESTRES);
        }
    }
}
