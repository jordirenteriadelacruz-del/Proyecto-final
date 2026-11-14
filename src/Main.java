import estructuras.Cola;
import excepciones.ArchivoInvalidoException;
import modelo.ResumenBatch;
import modelo.SistemaAcademico;
import modelo.SolicitudInscripcion;
import util.LectorCSV;

public class Main {
    public static void main(String[] args) throws Exception {
        SistemaAcademico s = new SistemaAcademico();
        s.registrarEstudiante("2024001", "Juan Perez", "juan@u.edu", 1);
        s.registrarEstudiante("2024002", "Maria Lopez", "maria@u.edu", 1);
        s.registrarEstudiante("2024003", "Carlos Ruiz", "carlos@u.edu", 1);
        s.registrarEstudiante("2024004", "Laura Diaz", "laura@u.edu", 2);

        s.crearMateria("CALC101", "Calculo I", 2, 4);
        s.crearMateria("CALC102", "Calculo II", 5, 4).agregarPrerequisito("CALC101");
        s.registrarNota("2024004", 1, "CALC101", 4.0);   // Laura ya aprobó Cálculo I

        try {
            Cola<SolicitudInscripcion> cola = LectorCSV.leer("datos/inscripciones.csv");
            System.out.println("Se encolaron " + cola.getTamano() + " solicitudes.");
            ResumenBatch resumen = s.procesarBatch(cola);
            resumen.mostrar();
        } catch (ArchivoInvalidoException e) {
            System.out.println("Error: ArchivoInvalidoException - " + e.getMessage());
        }
    }
}