import estructuras.Cola;
import estructuras.GrafoEdificios;
import estructuras.ListaEnlazada;
import estructuras.MatrizHorario;
import excepciones.*;
import modelo.*;
import util.ConsolaUtil;
import util.LectorCSV;

import java.util.NoSuchElementException;

/** Clase principal: menú interactivo por consola. Solo habla con SistemaAcademico. */
public class Main {
    private static final SistemaAcademico sistema = new SistemaAcademico();
    private static boolean datosEjemploCargados = false;

    public static void main(String[] args) {
        try {
            boolean salir = false;
            while (!salir) {
                mostrarMenu();
                int opcion = ConsolaUtil.leerEntero("Seleccione una opcion: ");
                if (opcion == 22) {
                    salir = true;
                    System.out.println("Hasta luego.");
                } else {
                    ejecutarOpcion(opcion);
                    ConsolaUtil.pausar();
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nEntrada cerrada. Saliendo...");
        }
    }

    // ===================== MENÚ =====================

    private static void mostrarMenu() {
        System.out.println();
        System.out.println("============================================================");
        System.out.println("PLANIFICACION ACADEMICA - SISTEMA UNIVERSITARIO");
        System.out.println("============================================================");
        System.out.println("=== GESTION DE ESTUDIANTES ===");
        System.out.println("1. Registrar estudiante");
        System.out.println("2. Buscar estudiante por ID");
        System.out.println("3. Listar todos los estudiantes");
        System.out.println("4. Eliminar estudiante");
        System.out.println("=== GESTION DE MATERIAS ===");
        System.out.println("5. Crear materia");
        System.out.println("6. Agregar pre-requisito");
        System.out.println("7. Mostrar pre-requisitos");
        System.out.println("8. Inscribir estudiante");
        System.out.println("9. Cancelar inscripcion");
        System.out.println("10. Mostrar cola de espera");
        System.out.println("=== GESTION DE HORARIOS ===");
        System.out.println("11. Reservar horario en aula");
        System.out.println("12. Liberar horario");
        System.out.println("13. Consultar disponibilidad");
        System.out.println("=== RUTAS ENTRE EDIFICIOS ===");
        System.out.println("14. Agregar conexion entre edificios");
        System.out.println("15. Calcular ruta mas corta");
        System.out.println("=== REPORTES ACADEMICOS ===");
        System.out.println("16. Registrar nota");
        System.out.println("17. Ver reporte academico");
        System.out.println("18. Navegador de reportes (atras/adelante)");
        System.out.println("=== SISTEMA DESHACER/REHACER ===");
        System.out.println("19. Deshacer ultima operacion");
        System.out.println("20. Rehacer ultima operacion");
        System.out.println("=== PROCESAMIENTO POR LOTES ===");
        System.out.println("21. Procesar archivo CSV");
        System.out.println("=== CONFIGURACION (aulas, edificios, facultades, listados) ===");
        System.out.println("0. Abrir menu de configuracion");
        System.out.println("=== SALIR ===");
        System.out.println("22. Salir");
    }

    /** Ejecuta la opción elegida. Los errores se capturan aquí y se muestran sin cerrar el programa. */
    private static void ejecutarOpcion(int opcion) {
        try {
            switch (opcion) {
                case 0:  menuConfiguracion(); break;
                case 1:  registrarEstudiante(); break;
                case 2:  buscarEstudiante(); break;
                case 3:  listarEstudiantes(); break;
                case 4:  eliminarEstudiante(); break;
                case 5:  crearMateria(); break;
                case 6:  agregarPrerequisito(); break;
                case 7:  mostrarPrerequisitos(); break;
                case 8:  inscribir(); break;
                case 9:  cancelarInscripcion(); break;
                case 10: mostrarColaEspera(); break;
                case 11: reservarHorario(); break;
                case 12: liberarHorario(); break;
                case 13: consultarDisponibilidad(); break;
                case 14: agregarConexion(); break;
                case 15: calcularRuta(); break;
                case 16: registrarNota(); break;
                case 17: verReporte(); break;
                case 18: navegarReportes(); break;
                case 19: deshacer(); break;
                case 20: rehacer(); break;
                case 21: procesarBatch(); break;
                default: System.out.println("Opcion invalida. Elija un numero del menu.");
            }
        } catch (NoSuchElementException e) {
            throw e;   // entrada cerrada: lo maneja main
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    private static void mostrarError(Exception e) {
        if (e instanceof IllegalArgumentException || e instanceof IllegalStateException) {
            System.out.println("Error: " + e.getMessage());
        } else {
            System.out.println("Error: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }

    // ===================== ESTUDIANTES =====================

    private static void registrarEstudiante() {
        System.out.println("--- REGISTRO DE ESTUDIANTE ---");
        String id = ConsolaUtil.leerTexto("ID: ");
        String nombre = ConsolaUtil.leerTexto("Nombre: ");
        String email = ConsolaUtil.leerTexto("Email: ");
        int semestre = ConsolaUtil.leerEntero("Semestre actual: ");
        sistema.registrarEstudiante(id, nombre, email, semestre);
        System.out.println("Estudiante registrado exitosamente.");
    }

    private static void buscarEstudiante() throws EstudianteNoEncontradoException {
        System.out.println("--- BUSCAR ESTUDIANTE ---");
        String id = ConsolaUtil.leerTexto("ID: ");
        Estudiante e = sistema.buscarEstudiante(id);
        System.out.println("Resultado encontrado:");
        e.mostrarInformacion();
    }

    private static void listarEstudiantes() {
        System.out.println("--- ESTUDIANTES REGISTRADOS ---");
        if (sistema.listarEstudiantes().isEmpty()) {
            System.out.println("No hay estudiantes registrados.");
            return;
        }
        for (Estudiante e : sistema.listarEstudiantes()) {
            System.out.println(e.getId() + " - " + e.getNombre() + " (semestre " + e.getSemestre() + ")");
        }
        System.out.println("Total: " + sistema.listarEstudiantes().size());
    }

    private static void eliminarEstudiante() throws EstudianteNoEncontradoException {
        System.out.println("--- ELIMINAR ESTUDIANTE ---");
        String id = ConsolaUtil.leerTexto("ID: ");
        System.out.println(sistema.eliminarEstudiante(id));
        System.out.println("(Puede deshacerlo con la opcion 19)");
    }

    // ===================== MATERIAS =====================

    private static void crearMateria() {
        System.out.println("--- CREAR MATERIA ---");
        String codigo = ConsolaUtil.leerTexto("Codigo: ");
        String nombre = ConsolaUtil.leerTexto("Nombre: ");
        int cupos = ConsolaUtil.leerEntero("Cupos maximos: ");
        int creditos = ConsolaUtil.leerEntero("Creditos: ");
        Materia m = sistema.crearMateria(codigo, nombre, cupos, creditos);
        System.out.println("Materia creada: " + m);
    }

    private static void agregarPrerequisito() throws MateriaNoEncontradaException {
        System.out.println("--- AGREGAR PRE-REQUISITO ---");
        Materia m = sistema.buscarMateria(ConsolaUtil.leerTexto("Codigo de la materia: "));
        Materia prereq = sistema.buscarMateria(ConsolaUtil.leerTexto("Codigo del pre-requisito: "));
        m.agregarPrerequisito(prereq.getCodigo());
        System.out.println(prereq.getCodigo() + " agregado como pre-requisito de " + m.getCodigo());
    }

    private static void mostrarPrerequisitos() throws MateriaNoEncontradaException {
        System.out.println("--- PRE-REQUISITOS ---");
        sistema.buscarMateria(ConsolaUtil.leerTexto("Codigo de la materia: ")).mostrarPrerequisitos();
    }

    private static void inscribir()
            throws EstudianteNoEncontradoException, MateriaNoEncontradaException,
                   PreRequisitoNoAprobadoException {
        System.out.println("--- INSCRIBIR ESTUDIANTE ---");
        String id = ConsolaUtil.leerTexto("ID del estudiante: ");
        String codigo = ConsolaUtil.leerTexto("Codigo de la materia: ");
        SistemaAcademico.ResultadoInscripcion r = sistema.inscribir(id, codigo);
        if (r == SistemaAcademico.ResultadoInscripcion.INSCRITO) {
            System.out.println("Inscripcion exitosa");
        } else {
            System.out.println("Materia llena. Agregada a COLA DE ESPERA");
        }
    }

    private static void cancelarInscripcion()
            throws EstudianteNoEncontradoException, MateriaNoEncontradaException {
        System.out.println("--- CANCELAR INSCRIPCION ---");
        String id = ConsolaUtil.leerTexto("ID del estudiante: ");
        String codigo = ConsolaUtil.leerTexto("Codigo de la materia: ");
        System.out.println(sistema.cancelarInscripcion(id, codigo));
    }

    private static void mostrarColaEspera() throws MateriaNoEncontradaException {
        System.out.println("--- MOSTRAR COLA DE ESPERA ---");
        sistema.buscarMateria(ConsolaUtil.leerTexto("Codigo de la materia: ")).mostrarColaEspera();
    }

    // ===================== HORARIOS =====================

    private static void reservarHorario()
            throws MateriaNoEncontradaException, AulaNoEncontradaException, HorarioConflictivoException {
        System.out.println("--- RESERVAR HORARIO EN AULA ---");
        String codigo = ConsolaUtil.leerTexto("Codigo de la materia: ");
        String aula = ConsolaUtil.leerTexto("Aula: ");
        int dia = ConsolaUtil.leerEntero("Dia (0=Domingo, 1=Lunes ... 6=Sabado): ");
        int hora = ConsolaUtil.leerEntero("Hora (0-23): ");
        int duracion = ConsolaUtil.leerEntero("Duracion (horas): ");
        System.out.println(sistema.cambiarHorario(codigo, aula, dia, hora, duracion));
        System.out.println("Reserva exitosa. (Puede deshacerla con la opcion 19)");
    }

    private static void liberarHorario()
            throws MateriaNoEncontradaException, HorarioConflictivoException {
        System.out.println("--- LIBERAR HORARIO ---");
        String codigo = ConsolaUtil.leerTexto("Codigo de la materia: ");
        System.out.println(sistema.liberarHorario(codigo));
    }

    private static void consultarDisponibilidad() throws AulaNoEncontradaException {
        System.out.println("--- CONSULTAR DISPONIBILIDAD ---");
        Aula aula = sistema.buscarAula(ConsolaUtil.leerTexto("Aula: "));
        int dia = ConsolaUtil.leerEntero("Dia (0=Domingo, 1=Lunes ... 6=Sabado): ");
        int hora = ConsolaUtil.leerEntero("Hora (0-23): ");
        boolean libre = aula.consultarDisponibilidad(dia, hora);
        System.out.println(MatrizHorario.getNombreDia(dia) + " " + hora + ":00 -> "
                + (libre ? "LIBRE" : "OCUPADO"));
    }

    // ===================== RUTAS =====================

    private static void agregarConexion() {
        System.out.println("--- AGREGAR CONEXION ENTRE EDIFICIOS ---");
        GrafoEdificios grafo = sistema.getGrafo();
        if (grafo.getCantidad() < 2) {
            System.out.println("Debe registrar al menos 2 edificios (menu de configuracion, opcion 0).");
            return;
        }
        grafo.mostrarEdificios();
        String a = ConsolaUtil.leerTexto("Edificio A: ");
        String b = ConsolaUtil.leerTexto("Edificio B: ");
        int metros = ConsolaUtil.leerEntero("Distancia en metros: ");
        grafo.agregarConexion(a, b, metros);
        System.out.println("Conexion agregada: " + a + " <-> " + b + " (" + metros + "m)");
    }

    private static void calcularRuta() {
        System.out.println("--- CALCULAR RUTA MAS CORTA ---");
        GrafoEdificios grafo = sistema.getGrafo();
        if (grafo.getCantidad() < 2) {
            System.out.println("Debe registrar al menos 2 edificios (menu de configuracion, opcion 0).");
            return;
        }
        grafo.mostrarEdificios();
        String origen = ConsolaUtil.leerTexto("Origen: ");
        String destino = ConsolaUtil.leerTexto("Destino: ");
        GrafoEdificios.Ruta ruta = grafo.rutaMasCorta(origen, destino);
        System.out.println("--- RESULTADO ---");
        if (ruta == null) {
            System.out.println("No existe un camino entre " + origen + " y " + destino);
            return;
        }
        System.out.println("Ruta mas corta:");
        System.out.println(ruta);
        System.out.println("Distancia TOTAL: " + ruta.getTotal() + " metros");
    }

    // ===================== NOTAS Y REPORTES =====================

    private static void registrarNota()
            throws EstudianteNoEncontradoException, MateriaNoEncontradaException {
        System.out.println("--- REGISTRAR NOTA ---");
        String id = ConsolaUtil.leerTexto("ID del estudiante: ");
        sistema.buscarEstudiante(id);   // falla pronto si no existe
        int semestre = ConsolaUtil.leerEntero("Semestre (1-10): ");
        Materia materia = sistema.buscarMateria(ConsolaUtil.leerTexto("Codigo de la materia: "));
        double nota = ConsolaUtil.leerDecimal("Nota (0.0 - 5.0): ");
        System.out.println(sistema.registrarNota(id, semestre, materia.getCodigo(), nota));
    }

    private static void verReporte() throws EstudianteNoEncontradoException {
        System.out.println("--- VER REPORTE ACADEMICO ---");
        String id = ConsolaUtil.leerTexto("ID del estudiante: ");
        System.out.println("1. Reporte completo");
        System.out.println("2. Materias reprobadas");
        int tipo = ConsolaUtil.leerEntero("Tipo de reporte: ");
        String reporte;
        if (tipo == 1) {
            reporte = sistema.verReporteAcademico(id);
        } else if (tipo == 2) {
            reporte = sistema.verReporteReprobadas(id);
        } else {
            System.out.println("Tipo de reporte invalido.");
            return;
        }
        System.out.println();
        System.out.println(reporte);
    }

    private static void navegarReportes() {
        NavegadorReportes nav = sistema.getNavegador();
        if (nav.getActual() == null) {
            System.out.println("Aun no ha visto ningun reporte. Use primero la opcion 17.");
            return;
        }
        boolean volver = false;
        while (!volver) {
            System.out.println("\n=== REPORTE ACTUAL ===");
            System.out.println(nav.getActual());
            System.out.println("\n1. Atras" + (nav.hayAtras() ? "" : " (no hay anteriores)"));
            System.out.println("2. Adelante" + (nav.hayAdelante() ? "" : " (no hay siguientes)"));
            System.out.println("3. Volver al menu principal");
            int op = ConsolaUtil.leerEntero("Seleccione: ");
            switch (op) {
                case 1:
                    if (nav.hayAtras()) nav.irAtras();
                    else System.out.println("No hay reportes anteriores.");
                    break;
                case 2:
                    if (nav.hayAdelante()) nav.irAdelante();
                    else System.out.println("No hay reportes siguientes.");
                    break;
                case 3:
                    volver = true;
                    break;
                default:
                    System.out.println("Opcion invalida.");
            }
        }
    }

    // ===================== DESHACER / REHACER / BATCH =====================

    private static void deshacer()
            throws PilaDeshacerVaciaException, HorarioConflictivoException, CupoLlenoException {
        System.out.println("--- DESHACER ---");
        System.out.println("Operacion deshecha: " + sistema.deshacer());
    }

    private static void rehacer()
            throws PilaRehacerVaciaException, HorarioConflictivoException, CupoLlenoException {
        System.out.println("--- REHACER ---");
        System.out.println("Operacion rehecha: " + sistema.rehacer());
    }

    private static void procesarBatch() throws ArchivoInvalidoException {
        System.out.println("--- PROCESAMIENTO MASIVO (BATCH) ---");
        String ruta = ConsolaUtil.leerTexto("Archivo (ENTER = datos/inscripciones.csv): ");
        if (ruta.isEmpty()) {
            ruta = "datos/inscripciones.csv";
        }
        System.out.println("Archivo: " + ruta);
        Cola cola = LectorCSV.leer(ruta);
        System.out.println("Se encolaron " + cola.getTamano() + " solicitudes.");
        ResumenBatch resumen = sistema.procesarBatch(cola);
        resumen.mostrar();
    }

    // ===================== MENÚ DE CONFIGURACIÓN =====================

    private static void menuConfiguracion() {
        boolean volver = false;
        while (!volver) {
            System.out.println("\n--- CONFIGURACION ---");
            System.out.println("1. Crear aula");
            System.out.println("2. Listar aulas (ordenadas por nombre)");
            System.out.println("3. Registrar edificio");
            System.out.println("4. Listar edificios");
            System.out.println("5. Registrar facultad");
            System.out.println("6. Listar facultades");
            System.out.println("7. Listar materias");
            System.out.println("8. Ver historial de materias cursadas de un estudiante");
            System.out.println("9. Cargar datos de ejemplo");
            System.out.println("0. Volver al menu principal");
            int op = ConsolaUtil.leerEntero("Seleccione: ");
            try {
                switch (op) {
                    case 1: crearAula(); break;
                    case 2: listarAulas(); break;
                    case 3: registrarEdificio(); break;
                    case 4: listarEdificios(); break;
                    case 5: registrarFacultad(); break;
                    case 6: listarFacultades(); break;
                    case 7: listarMaterias(); break;
                    case 8: verHistorialMaterias(); break;
                    case 9: cargarDatosEjemplo(); break;
                    case 0: volver = true; break;
                    default: System.out.println("Opcion invalida.");
                }
            } catch (NoSuchElementException e) {
                throw e;
            } catch (Exception e) {
                mostrarError(e);
            }
        }
    }

    private static void crearAula() {
        String nombre = ConsolaUtil.leerTexto("Nombre del aula (ej. 101): ");
        int capacidad = ConsolaUtil.leerEntero("Capacidad: ");
        System.out.println("Aula creada: " + sistema.crearAula(nombre, capacidad));
    }

    private static void listarAulas() {
        if (sistema.listarAulas().isEmpty()) {
            System.out.println("No hay aulas registradas.");
            return;
        }
        for (Aula a : sistema.listarAulas()) {
            System.out.println(a);
        }
    }

    private static void registrarEdificio() {
        String nombre = ConsolaUtil.leerTexto("Nombre del edificio: ");
        int indice = sistema.getGrafo().agregarEdificio(nombre);
        System.out.println("Edificio registrado con indice " + indice);
    }

    private static void listarEdificios() {
        if (sistema.getGrafo().getCantidad() == 0) {
            System.out.println("No hay edificios registrados.");
            return;
        }
        sistema.getGrafo().mostrarEdificios();
    }

    private static void registrarFacultad() {
        String codigo = ConsolaUtil.leerTexto("Codigo de la facultad: ");
        String nombre = ConsolaUtil.leerTexto("Nombre de la facultad: ");
        sistema.agregarFacultad(codigo, nombre);
        System.out.println("Facultad registrada.");
    }

    private static void listarFacultades() {
        Facultad[] facultades = sistema.getFacultades();
        if (facultades.length == 0) {
            System.out.println("No hay facultades registradas.");
            return;
        }
        for (int i = 0; i < facultades.length; i++) {
            System.out.println((i + 1) + ". " + facultades[i]);
        }
    }

    private static void listarMaterias() {
        if (sistema.listarMaterias().isEmpty()) {
            System.out.println("No hay materias registradas.");
            return;
        }
        for (Materia m : sistema.listarMaterias()) {
            String horario = m.tieneHorario()
                    ? " | " + m.getAula().getNombre() + ", " + MatrizHorario.getNombreDia(m.getDia())
                      + " " + m.getHora() + ":00 (" + m.getDuracion() + " h)"
                    : " | sin horario";
            System.out.println(m + horario);
        }
    }

    private static void verHistorialMaterias() throws EstudianteNoEncontradoException {
        Estudiante e = sistema.buscarEstudiante(ConsolaUtil.leerTexto("ID del estudiante: "));
        ListaEnlazada historial = e.getHistorialMaterias();
        System.out.println("Historial de materias cursadas de " + e.getNombre() + ":");
        if (historial.estaVacia()) {
            System.out.println("  (sin materias cursadas)");
            return;
        }
        Object[] codigos = historial.aArreglo();
        for (int i = 0; i < codigos.length; i++) {
            System.out.println("  - " + codigos[i]);
        }
    }

    /** Datos de prueba para la demostración (las notas se cargan directo: no entran al deshacer). */
    private static void cargarDatosEjemplo() {
        if (datosEjemploCargados) {
            System.out.println("Los datos de ejemplo ya fueron cargados.");
            return;
        }
        sistema.agregarFacultad("ING", "Ingenieria");
        sistema.agregarFacultad("CIE", "Ciencias");
        sistema.agregarFacultad("ECO", "Economia");

        GrafoEdificios g = sistema.getGrafo();
        g.agregarEdificio("Ingenieria");
        g.agregarEdificio("Biblioteca");
        g.agregarEdificio("Cafeteria");
        g.agregarEdificio("Rectoria");
        g.agregarEdificio("Laboratorios");
        g.agregarConexion("Ingenieria", "Biblioteca", 200);
        g.agregarConexion("Ingenieria", "Cafeteria", 150);
        g.agregarConexion("Cafeteria", "Rectoria", 180);
        g.agregarConexion("Biblioteca", "Rectoria", 400);
        g.agregarConexion("Laboratorios", "Biblioteca", 100);

        sistema.crearAula("101", 30);
        sistema.crearAula("102", 25);
        sistema.crearAula("201", 40);

        sistema.crearMateria("CALC101", "Calculo I", 3, 4);
        sistema.crearMateria("CALC102", "Calculo II", 3, 4).agregarPrerequisito("CALC101");
        sistema.crearMateria("FIS101", "Fisica I", 30, 3);
        sistema.crearMateria("FIS102", "Fisica II", 30, 3).agregarPrerequisito("FIS101");
        sistema.crearMateria("PROG101", "Programacion I", 30, 4);
        sistema.crearMateria("MATDIS", "Matematicas Discretas", 30, 3);

        Estudiante ana = sistema.registrarEstudiante("2024001", "Ana Maria Gomez", "ana.gomez@universidad.edu", 3);
        sistema.registrarEstudiante("2024002", "Juan Perez", "juan.perez@universidad.edu", 1);
        sistema.registrarEstudiante("2024003", "Maria Lopez", "maria.lopez@universidad.edu", 1);
        sistema.registrarEstudiante("2024004", "Carlos Ruiz", "carlos.ruiz@universidad.edu", 1);
        sistema.registrarEstudiante("2024005", "Laura Diaz", "laura.diaz@universidad.edu", 1);
        sistema.registrarEstudiante("2024006", "Pablo Ortiz", "pablo.ortiz@universidad.edu", 1);

        ana.registrarNota(1, "CALC101", 4.5);
        ana.registrarNota(1, "FIS101", 2.8);
        ana.registrarNota(1, "PROG101", 5.0);
        ana.registrarNota(2, "CALC102", 3.5);
        ana.registrarNota(2, "FIS102", 3.0);
        ana.registrarNota(2, "MATDIS", 2.5);

        datosEjemploCargados = true;
        System.out.println("Datos de ejemplo cargados: 3 facultades, 5 edificios, 3 aulas, 6 materias y 6 estudiantes.");
    }
}
