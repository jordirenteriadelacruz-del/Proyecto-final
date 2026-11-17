package modelo;

import estructuras.Cola;
import estructuras.GrafoEdificios;
import estructuras.Pila;
import excepciones.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.TreeMap;

/**
 * Clase central: guarda los mapas, las facultades, el grafo de edificios
 * y las dos pilas de deshacer/rehacer. El menú solo habla con esta clase.
 */
public class SistemaAcademico {
    public enum ResultadoInscripcion { INSCRITO, EN_ESPERA }

    public static final int MAX_FACULTADES = 5;

    private final HashMap<String, Estudiante> estudiantes = new HashMap<>();   // índice rápido por ID
    private final TreeMap<String, Aula> aulas = new TreeMap<>(String.CASE_INSENSITIVE_ORDER); // ordenadas por nombre
    private final HashMap<String, Materia> materias = new HashMap<>();
    private final Facultad[] facultades = new Facultad[MAX_FACULTADES];
    private int cantidadFacultades;
    private final GrafoEdificios grafo = new GrafoEdificios();

    private final Pila pilaDeshacer = new Pila();   // guarda objetos Operacion
    private final Pila pilaRehacer = new Pila();    // guarda objetos Operacion
    private final NavegadorReportes navegador = new NavegadorReportes();

    // ===================== ESTUDIANTES =====================

    public Estudiante registrarEstudiante(String id, String nombre, String email, int semestre) {
        if (estudiantes.containsKey(id.trim())) {
            throw new IllegalArgumentException("Ya existe un estudiante con ID: " + id);
        }
        Estudiante nuevo = new Estudiante(id, nombre, email, semestre);
        estudiantes.put(nuevo.getId(), nuevo);
        return nuevo;
    }

    public Estudiante buscarEstudiante(String id) throws EstudianteNoEncontradoException {
        Estudiante e = estudiantes.get(id == null ? "" : id.trim());
        if (e == null) {
            throw new EstudianteNoEncontradoException("No existe estudiante con ID: " + id);
        }
        return e;
    }

    public Collection<Estudiante> listarEstudiantes() {
        return Collections.unmodifiableCollection(estudiantes.values());
    }

    /** Baja definitiva (deshacible). No se permite si tiene inscripciones o está en una cola de espera. */
    public String eliminarEstudiante(String id) throws EstudianteNoEncontradoException {
        Estudiante e = buscarEstudiante(id);
        for (Materia m : materias.values()) {
            if (m.estaInscrito(e) || m.estaEnEspera(e)) {
                throw new IllegalStateException("No se puede eliminar: " + e.getNombre()
                        + " esta inscrito o en espera en " + m.getCodigo() + ". Cancela primero.");
            }
        }
        OperacionEliminarEstudiante op = new OperacionEliminarEstudiante(estudiantes, e);
        String mensaje = op.ejecutar();
        registrarOperacion(op);
        return mensaje;
    }

    // ===================== MATERIAS =====================

    public Materia crearMateria(String codigo, String nombre, int cupos, int creditos) {
        Materia nueva = new Materia(codigo, nombre, cupos, creditos);
        if (materias.containsKey(nueva.getCodigo())) {
            throw new IllegalArgumentException("Ya existe la materia " + nueva.getCodigo());
        }
        materias.put(nueva.getCodigo(), nueva);
        return nueva;
    }

    public Materia buscarMateria(String codigo) throws MateriaNoEncontradaException {
        Materia m = materias.get(codigo == null ? "" : codigo.trim().toUpperCase());
        if (m == null) {
            throw new MateriaNoEncontradaException("No existe la materia " + codigo);
        }
        return m;
    }

    public Collection<Materia> listarMaterias() {
        return Collections.unmodifiableCollection(materias.values());
    }

    /**
     * Inscribe a un estudiante. Si la materia está llena, lo manda a la cola de espera.
     * Solo las inscripciones reales se guardan para deshacer.
     */
    public ResultadoInscripcion inscribir(String idEstudiante, String codigoMateria)
            throws EstudianteNoEncontradoException, MateriaNoEncontradaException,
                   PreRequisitoNoAprobadoException {
        Estudiante e = buscarEstudiante(idEstudiante);
        Materia m = buscarMateria(codigoMateria);

        if (m.estaInscrito(e)) {
            throw new IllegalArgumentException(e.getNombre() + " ya esta inscrito en " + m.getCodigo());
        }
        if (m.estaEnEspera(e)) {
            throw new IllegalArgumentException(e.getNombre() + " ya esta en la cola de espera de " + m.getCodigo());
        }
        m.verificarPrerequisitos(e);

        OperacionInscribir op = new OperacionInscribir(e, m);
        try {
            op.ejecutar();
            registrarOperacion(op);
            return ResultadoInscripcion.INSCRITO;
        } catch (CupoLlenoException ex) {
            m.encolarEspera(e);   // materia llena: se maneja mandándolo a la cola
            return ResultadoInscripcion.EN_ESPERA;
        }
    }

    /** Cancela la inscripción (deshacible) o saca al estudiante de la cola de espera. */
    public String cancelarInscripcion(String idEstudiante, String codigoMateria)
            throws EstudianteNoEncontradoException, MateriaNoEncontradaException {
        Estudiante e = buscarEstudiante(idEstudiante);
        Materia m = buscarMateria(codigoMateria);

        if (m.estaInscrito(e)) {
            OperacionCancelar op = new OperacionCancelar(e, m);
            String mensaje = op.ejecutar();
            registrarOperacion(op);
            return mensaje;
        }
        if (m.retirarDeEspera(e)) {
            return e.getNombre() + " salio de la cola de espera de " + m.getCodigo();
        }
        throw new IllegalArgumentException(e.getNombre() + " no esta inscrito ni en espera en " + m.getCodigo());
    }

    // ===================== NOTAS =====================

    public String registrarNota(String idEstudiante, int semestre, String codigoMateria, double nota)
            throws EstudianteNoEncontradoException {
        Estudiante e = buscarEstudiante(idEstudiante);
        OperacionRegistrarNota op = new OperacionRegistrarNota(
                e, semestre, codigoMateria.trim().toUpperCase(), nota);
        String mensaje = op.ejecutar();
        registrarOperacion(op);
        return mensaje;
    }

    // ===================== AULAS Y HORARIOS =====================

    public Aula crearAula(String nombre, int capacidad) {
        Aula nueva = new Aula(nombre, capacidad);
        if (aulas.containsKey(nueva.getNombre())) {
            throw new IllegalArgumentException("Ya existe el aula " + nueva.getNombre());
        }
        aulas.put(nueva.getNombre(), nueva);
        return nueva;
    }

    public Aula buscarAula(String nombre) throws AulaNoEncontradaException {
        Aula a = aulas.get(nombre == null ? "" : nombre.trim());
        if (a == null) {
            throw new AulaNoEncontradaException("No existe el aula " + nombre);
        }
        return a;
    }

    /** Las aulas salen ordenadas por nombre gracias al TreeMap. */
    public Collection<Aula> listarAulas() {
        return Collections.unmodifiableCollection(aulas.values());
    }

    /** Asigna o cambia el horario de una materia (deshacible). */
    public String cambiarHorario(String codigoMateria, String nombreAula, int dia, int hora, int duracion)
            throws MateriaNoEncontradaException, AulaNoEncontradaException, HorarioConflictivoException {
        Materia m = buscarMateria(codigoMateria);
        Aula nueva = buscarAula(nombreAula);

        Aula anterior = m.tieneHorario() ? m.getAula() : null;
        OperacionCambiarHorario op = new OperacionCambiarHorario(m,
                anterior, m.getDia(), m.getHora(), m.getDuracion(),
                nueva, dia, hora, duracion);
        String mensaje = op.ejecutar();   // lanza HorarioConflictivoException si choca
        registrarOperacion(op);
        return mensaje;
    }

    /** Libera el horario de una materia (deshacible). */
    public String liberarHorario(String codigoMateria)
            throws MateriaNoEncontradaException, HorarioConflictivoException {
        Materia m = buscarMateria(codigoMateria);
        if (!m.tieneHorario()) {
            throw new IllegalStateException(m.getCodigo() + " no tiene horario asignado");
        }
        OperacionCambiarHorario op = new OperacionCambiarHorario(m,
                m.getAula(), m.getDia(), m.getHora(), m.getDuracion(),
                null, 0, 0, 0);
        String mensaje = op.ejecutar();
        registrarOperacion(op);
        return mensaje;
    }

    // ===================== FACULTADES Y EDIFICIOS =====================

    public void agregarFacultad(String codigo, String nombre) {
        if (cantidadFacultades >= MAX_FACULTADES) {
            throw new IllegalStateException("Ya se registraron las " + MAX_FACULTADES + " facultades");
        }
        facultades[cantidadFacultades++] = new Facultad(codigo, nombre);
    }

    public Facultad[] getFacultades() {
        return Arrays.copyOf(facultades, cantidadFacultades);
    }

    public GrafoEdificios getGrafo() { return grafo; }

    // ===================== REPORTES =====================

    /** Genera el reporte completo y lo registra en el navegador. */
    public String verReporteAcademico(String idEstudiante) throws EstudianteNoEncontradoException {
        Estudiante e = buscarEstudiante(idEstudiante);
        String reporte = ReporteAcademico.generarCompleto(e);
        navegador.visitar(reporte);
        return reporte;
    }

    /** Genera el reporte de reprobadas y lo registra en el navegador. */
    public String verReporteReprobadas(String idEstudiante) throws EstudianteNoEncontradoException {
        Estudiante e = buscarEstudiante(idEstudiante);
        String reporte = ReporteAcademico.generarReprobadas(e);
        navegador.visitar(reporte);
        return reporte;
    }

    public NavegadorReportes getNavegador() { return navegador; }

    // ===================== PROCESAMIENTO POR LOTES =====================

    /**
     * Procesa la cola de solicitudes en orden (FIFO), intentando inscribir a cada estudiante.
     * Cada fallo se atiende y se anota con su motivo, sin detener el resto del lote.
     * La cola guarda objetos SolicitudInscripcion.
     */
    public ResumenBatch procesarBatch(Cola cola) {
        ResumenBatch resumen = new ResumenBatch();
        int total = cola.getTamano();
        int numero = 0;

        while (!cola.estaVacia()) {
            SolicitudInscripcion s = (SolicitudInscripcion) cola.desencolar();   // cast: la cola guarda Object
            numero++;
            String prefijo = "[" + numero + "/" + total + "] " + s.getIdEstudiante()
                    + " -> " + s.getCodigoMateria() + " -> ";
            try {
                ResultadoInscripcion r = inscribir(s.getIdEstudiante(), s.getCodigoMateria());
                if (r == ResultadoInscripcion.INSCRITO) {
                    resumen.registrarExitosa(prefijo + "Exitosa");
                } else {
                    resumen.registrarEnEspera(prefijo + "En espera (materia llena)");
                }
            } catch (EstudianteNoEncontradoException | MateriaNoEncontradaException
                     | PreRequisitoNoAprobadoException | IllegalArgumentException e) {
                resumen.registrarFallida(prefijo + "Fallida: " + e.getMessage());
            }
        }
        return resumen;
    }

    // ===================== DESHACER / REHACER =====================

    private void registrarOperacion(Operacion op) {
        pilaDeshacer.apilar(op);
        pilaRehacer.vaciar();   // una acción nueva invalida lo que se podía rehacer
    }

    public String deshacer() throws PilaDeshacerVaciaException, HorarioConflictivoException, CupoLlenoException {
        if (pilaDeshacer.estaVacia()) {
            throw new PilaDeshacerVaciaException("No hay operaciones para deshacer");
        }
        Operacion op = (Operacion) pilaDeshacer.desapilar();   // cast: la pila guarda Object
        try {
            String mensaje = op.deshacer();
            pilaRehacer.apilar(op);
            return mensaje;
        } catch (HorarioConflictivoException | CupoLlenoException ex) {
            pilaDeshacer.apilar(op);   // no se pudo: la operación se queda donde estaba
            throw ex;
        }
    }

    public String rehacer() throws PilaRehacerVaciaException, HorarioConflictivoException, CupoLlenoException {
        if (pilaRehacer.estaVacia()) {
            throw new PilaRehacerVaciaException("No hay operaciones para rehacer");
        }
        Operacion op = (Operacion) pilaRehacer.desapilar();
        try {
            String mensaje = op.ejecutar();
            pilaDeshacer.apilar(op);
            return mensaje;
        } catch (HorarioConflictivoException | CupoLlenoException ex) {
            pilaRehacer.apilar(op);
            throw ex;
        }
    }
}
