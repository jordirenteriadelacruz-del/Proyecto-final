package modelo;

import estructuras.ListaEnlazada;
import java.util.Locale;

/** Genera los reportes de texto de un estudiante a partir de sus matrices de notas. */
public final class ReporteAcademico {

    private ReporteAcademico() { }   // clase de utilidad: no se instancia

    /** Reporte completo: notas por semestre, promedios y resumen. */
    public static String generarCompleto(Estudiante e) {
        StringBuilder sb = new StringBuilder();
        sb.append("--- REPORTE ACADEMICO ---\n");
        sb.append("Estudiante: ").append(e.getNombre()).append(" (ID: ").append(e.getId()).append(")\n");

        boolean hayNotas = false;
        for (int s = 1; s <= Estudiante.MAX_SEMESTRES; s++) {
            StringBuilder bloque = new StringBuilder();
            for (int c = 0; c < Estudiante.MAX_MATERIAS; c++) {
                Double nota = e.getNotaEn(s, c);
                if (nota != null) {
                    bloque.append("  ").append(e.getCodigoEn(s, c)).append(": ").append(nota).append("\n");
                }
            }
            if (bloque.length() > 0) {   // solo se muestran los semestres con notas
                hayNotas = true;
                sb.append("Semestre ").append(s).append(":\n").append(bloque);
                sb.append("  Promedio: ")
                  .append(String.format(Locale.US, "%.2f", e.promedioSemestre(s))).append("\n");
            }
        }
        if (!hayNotas) {
            sb.append("Sin notas registradas.\n");
        }

        sb.append("=== RESUMEN ===\n");
        sb.append("Promedio acumulado: ")
          .append(String.format(Locale.US, "%.2f", e.promedioAcumulado())).append("\n");
        sb.append("Materias aprobadas: ").append(e.contarAprobadas()).append("\n");
        sb.append("Materias reprobadas: ").append(e.contarReprobadas());
        return sb.toString();
    }

    /** Reporte solo con las materias reprobadas (nota menor a 3.0). */
    public static String generarReprobadas(Estudiante e) {
        StringBuilder sb = new StringBuilder();
        sb.append("--- MATERIAS REPROBADAS ---\n");
        sb.append("Estudiante: ").append(e.getNombre()).append(" (ID: ").append(e.getId()).append(")\n");

        ListaEnlazada reprobadas = e.materiasReprobadas();
        if (reprobadas.estaVacia()) {
            sb.append("No tiene materias reprobadas.");
        } else {
            Object[] lineas = reprobadas.aArreglo();
            for (int i = 0; i < lineas.length; i++) {
                sb.append("  - ").append(lineas[i]).append("\n");
            }
            sb.append("Total reprobadas: ").append(reprobadas.getTamano());
        }
        return sb.toString();
    }
}
