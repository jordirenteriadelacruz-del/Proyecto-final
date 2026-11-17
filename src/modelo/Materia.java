package modelo;

import estructuras.Cola;
import estructuras.ListaEnlazada;
import excepciones.ColaDeEsperaVaciaException;
import excepciones.CupoLlenoException;
import excepciones.PreRequisitoNoAprobadoException;

/**
 * Materia con pre-requisitos (lista enlazada), inscritos (lista enlazada)
 * y cola de espera (cola) para cuando se llenan los cupos.
 */
public class Materia {
    private final String codigo;
    private String nombre;
    private final int cuposMaximos;
    private final int creditos;

    private final ListaEnlazada prerequisitos = new ListaEnlazada();   // códigos (String)
    private final ListaEnlazada inscritos = new ListaEnlazada();       // objetos Estudiante
    private final Cola colaEspera = new Cola();                        // objetos Estudiante

    // Horario asignado (opcional)
    private Aula aula;
    private int dia;
    private int hora;
    private int duracion;

    public Materia(String codigo, String nombre, int cuposMaximos, int creditos) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código no puede estar vacío");
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        if (cuposMaximos <= 0 || creditos <= 0) {
            throw new IllegalArgumentException("Los cupos y los créditos deben ser mayores que 0");
        }
        this.codigo = codigo.trim().toUpperCase();
        this.nombre = nombre.trim();
        this.cuposMaximos = cuposMaximos;
        this.creditos = creditos;
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public int getCuposMaximos() { return cuposMaximos; }
    public int getCreditos() { return creditos; }
    public int getCuposDisponibles() { return cuposMaximos - inscritos.getTamano(); }

    // ------------------- PRE-REQUISITOS -------------------

    public void agregarPrerequisito(String codigoPrereq) {
        String c = codigoPrereq.trim().toUpperCase();
        if (c.equals(codigo)) {
            throw new IllegalArgumentException("Una materia no puede ser pre-requisito de sí misma");
        }
        if (prerequisitos.contiene(c)) {
            throw new IllegalArgumentException(c + " ya es pre-requisito de " + codigo);
        }
        prerequisitos.agregar(c);
    }

    /** Lanza excepción si el estudiante no aprobó TODOS los pre-requisitos. */
    public void verificarPrerequisitos(Estudiante estudiante) throws PreRequisitoNoAprobadoException {
        Object[] lista = prerequisitos.aArreglo();
        for (int i = 0; i < lista.length; i++) {
            String p = (String) lista[i];   // la lista guarda Object: se convierte a String
            if (!estudiante.aprobo(p)) {
                throw new PreRequisitoNoAprobadoException(estudiante.getNombre()
                        + " no ha aprobado el pre-requisito " + p + " de " + codigo);
            }
        }
    }

    public void mostrarPrerequisitos() {
        if (prerequisitos.estaVacia()) {
            System.out.println(codigo + " no tiene pre-requisitos.");
            return;
        }
        System.out.println("Pre-requisitos de " + codigo + " - " + nombre + ":");
        Object[] lista = prerequisitos.aArreglo();
        for (int i = 0; i < lista.length; i++) {
            System.out.println("  - " + lista[i]);
        }
    }

    // ------------------- INSCRITOS -------------------

    /** Inscribe al estudiante. Lanza CupoLlenoException si ya no hay cupos. */
    public void agregarInscrito(Estudiante estudiante) throws CupoLlenoException {
        if (getCuposDisponibles() <= 0) {
            throw new CupoLlenoException("La materia " + codigo + " esta llena");
        }
        inscritos.agregar(estudiante);
    }

    /** Quita al estudiante de los inscritos. Devuelve true si estaba inscrito. */
    public boolean retirarInscrito(Estudiante estudiante) {
        return inscritos.eliminar(estudiante);
    }

    public boolean estaInscrito(Estudiante estudiante) {
        return inscritos.contiene(estudiante);
    }

    // ------------------- COLA DE ESPERA -------------------

    public void encolarEspera(Estudiante estudiante) {
        colaEspera.encolar(estudiante);
    }

    public boolean estaEnEspera(Estudiante estudiante) {
        return colaEspera.contiene(estudiante);
    }

    /** Saca al primero de la cola de espera. */
    public Estudiante sacarSiguienteEnEspera() throws ColaDeEsperaVaciaException {
        if (colaEspera.estaVacia()) {
            throw new ColaDeEsperaVaciaException("No hay estudiantes en espera para " + codigo);
        }
        return (Estudiante) colaEspera.desencolar();   // la cola guarda Object: se convierte a Estudiante
    }

    public void mostrarColaEspera() {
        System.out.println("Materia: " + codigo + " - " + nombre);
        if (colaEspera.estaVacia()) {
            System.out.println("La cola de espera esta vacia.");
            return;
        }
        Object[] enEspera = colaEspera.aArreglo();
        for (int i = 0; i < enEspera.length; i++) {
            Estudiante e = (Estudiante) enEspera[i];
            System.out.println("Posicion " + (i + 1) + ": " + e.getNombre());
        }
        System.out.println("Total en espera: " + colaEspera.getTamano());
    }

    /**
     * Libera el cupo de un estudiante inscrito y, si hay cola de espera,
     * se lo asigna automáticamente al primero.
     *
     * @return el estudiante promovido desde la cola, o null si no había nadie esperando
     */
    public Estudiante liberarCupo(Estudiante estudiante) {
        if (!inscritos.eliminar(estudiante)) {
            return null;   // no estaba inscrito
        }
        try {
            Estudiante siguiente = sacarSiguienteEnEspera();
            inscritos.agregar(siguiente);
            return siguiente;
        } catch (ColaDeEsperaVaciaException e) {
            return null;   // caso normal: nadie esperaba, el cupo queda libre
        }
    }

    /** Deshace una promoción: el estudiante sale de inscritos y vuelve al FRENTE de la cola. */
    public void revertirPromocion(Estudiante promovido) {
        inscritos.eliminar(promovido);
        colaEspera.encolarAlFrente(promovido);
    }

    /** Saca al estudiante de la cola de espera (sin inscribirlo). */
    public boolean retirarDeEspera(Estudiante estudiante) {
        return colaEspera.eliminar(estudiante);
    }

    // ------------------- HORARIO -------------------

    public boolean tieneHorario() { return aula != null; }
    public Aula getAula() { return aula; }
    public int getDia() { return dia; }
    public int getHora() { return hora; }
    public int getDuracion() { return duracion; }

    public void asignarHorario(Aula aula, int dia, int hora, int duracion) {
        this.aula = aula;
        this.dia = dia;
        this.hora = hora;
        this.duracion = duracion;
    }

    public void limpiarHorario() {
        this.aula = null;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " (" + creditos + " creditos, cupos libres: "
                + getCuposDisponibles() + "/" + cuposMaximos + ")";
    }
}
