package modelo;

/**
 * Clase abstracta base de las personas del sistema.
 * Los atributos son privados (encapsulamiento) y se accede por getters/setters.
 */
public abstract class Persona {
    private String nombre;
    private final String id;     // el ID no cambia una vez creado
    private String email;

    public Persona(String id, String nombre, String email) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID no puede estar vacío");
        }
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        this.id = id.trim();
        this.nombre = nombre.trim();
        this.email = email;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public String getEmail() { return email; }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        this.nombre = nombre.trim();
    }

    public void setEmail(String email) { this.email = email; }

    /** Cada tipo de persona muestra su información a su manera (polimorfismo). */
    public abstract void mostrarInformacion();

    /** Dos personas son iguales si tienen el mismo ID. */
    @Override
    public boolean equals(Object otro) {
        if (this == otro) return true;
        if (!(otro instanceof Persona)) return false;
        return id.equals(((Persona) otro).id);
    }

    @Override
    public int hashCode() { return id.hashCode(); }
}