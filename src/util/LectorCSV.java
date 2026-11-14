package util;

import estructuras.Cola;
import excepciones.ArchivoInvalidoException;
import modelo.SolicitudInscripcion;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Lee el archivo CSV (idEstudiante,codigoMateria) y encola las solicitudes. */
public final class LectorCSV {

    private LectorCSV() { }   // clase de utilidad: no se instancia

    /**
     * Lee todo el archivo y devuelve la cola de solicitudes en el orden del archivo.
     * Se ignoran las líneas vacías, las que empiezan con # y el encabezado.
     *
     * @throws ArchivoInvalidoException si no existe, no se puede leer, está vacío
     *                                  o alguna línea no tiene el formato correcto
     */
    public static Cola<SolicitudInscripcion> leer(String ruta) throws ArchivoInvalidoException {
        if (ruta == null || ruta.trim().isEmpty()) {
            throw new ArchivoInvalidoException("Debe indicar la ruta del archivo");
        }
        Path path = Paths.get(ruta.trim());
        if (!Files.isRegularFile(path)) {
            throw new ArchivoInvalidoException("El archivo no existe: " + ruta);
        }

        Cola<SolicitudInscripcion> cola = new Cola<>();
        try (BufferedReader lector = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String linea;
            int numeroLinea = 0;
            boolean primeraDeDatos = true;

            while ((linea = lector.readLine()) != null) {
                numeroLinea++;
                if (numeroLinea == 1 && linea.startsWith("\uFEFF")) {
                    linea = linea.substring(1);   // quita la marca BOM que pone Excel
                }
                linea = linea.trim();
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }

                String[] partes = linea.split(",", -1);
                if (partes.length != 2 || partes[0].trim().isEmpty() || partes[1].trim().isEmpty()) {
                    throw new ArchivoInvalidoException("Formato incorrecto en la linea " + numeroLinea
                            + ": '" + linea + "' (se esperaba idEstudiante,codigoMateria)");
                }
                String id = partes[0].trim();
                String codigo = partes[1].trim();

                if (primeraDeDatos && id.equalsIgnoreCase("idEstudiante")) {
                    primeraDeDatos = false;   // era el encabezado
                    continue;
                }
                primeraDeDatos = false;

                cola.encolar(new SolicitudInscripcion(id, codigo));
            }
        } catch (IOException e) {
            throw new ArchivoInvalidoException("No se pudo leer el archivo: " + e.getMessage());
        }

        if (cola.estaVacia()) {
            throw new ArchivoInvalidoException("El archivo no contiene solicitudes");
        }
        return cola;
    }
}