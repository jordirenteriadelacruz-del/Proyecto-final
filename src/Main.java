import excepciones.PilaRehacerVaciaException;
import modelo.SistemaAcademico;

public class Main {
    public static void main(String[] args) throws Exception {
        SistemaAcademico s = new SistemaAcademico();
        s.registrarEstudiante("1", "Juan Perez", "j@u.edu", 1);
        s.registrarEstudiante("2", "Maria Lopez", "m@u.edu", 1);
        s.registrarEstudiante("3", "Carlos Ruiz", "c@u.edu", 1);
        s.crearMateria("CALC101", "Calculo I", 2, 4);

        System.out.println(s.inscribir("1", "CALC101"));   // INSCRITO
        System.out.println(s.inscribir("2", "CALC101"));   // INSCRITO
        System.out.println(s.inscribir("3", "CALC101"));   // EN_ESPERA
        s.buscarMateria("CALC101").mostrarColaEspera();

        System.out.println(s.cancelarInscripcion("1", "CALC101"));
        System.out.println(s.deshacer());
        s.buscarMateria("CALC101").mostrarColaEspera();
        System.out.println(s.rehacer());
        try {
            s.rehacer();
        } catch (PilaRehacerVaciaException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}¿