package modelo;

/** Facultad de la universidad. Se guardan en un arreglo fijo Facultad[5]. */
public class Facultad {
    private final String codigo;
    private String nombre;

    public Facultad(String codigo, String nombre) {
        this.codigo = codigo;
        this.nombre = nombre;
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    @Override
    public String toString() { return codigo + " - " + nombre; }
}