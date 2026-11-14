package modelo;

/** Una línea del CSV: un estudiante que quiere inscribirse en una materia. */
public class SolicitudInscripcion {
    private final String idEstudiante;
    private final String codigoMateria;

    public SolicitudInscripcion(String idEstudiante, String codigoMateria) {
        this.idEstudiante = idEstudiante;
        this.codigoMateria = codigoMateria;
    }

    public String getIdEstudiante() { return idEstudiante; }
    public String getCodigoMateria() { return codigoMateria; }

    @Override
    public String toString() { return idEstudiante + " -> " + codigoMateria; }
}