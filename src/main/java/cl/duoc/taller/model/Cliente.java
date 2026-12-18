package cl.duoc.taller.model;

/**
 * Dueno de uno o mas vehiculos.
 * ENCAPSULAMIENTO: atributos privados, se accede con getters y setters.
 */
public class Cliente {

    private int id;
    private String rut;
    private String nombre;
    private String telefono;

    /** SOBRECARGA de constructores: este es para un cliente nuevo (aun sin id). */
    public Cliente(String rut, String nombre, String telefono) {
        this(0, rut, nombre, telefono);
    }

    /** Este es para un cliente que ya viene de la base de datos. */
    public Cliente(int id, String rut, String nombre, String telefono) {
        this.id = id;
        this.rut = rut;
        this.nombre = nombre;
        this.telefono = telefono;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    /** Texto que se ve en los ComboBox y en las tablas. */
    @Override
    public String toString() {
        return nombre + " (" + rut + ")";
    }
}
