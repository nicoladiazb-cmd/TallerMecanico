package cl.duoc.taller.model;

/**
 * CLASE ABSTRACTA: reune lo comun de todos los vehiculos.
 * No se puede hacer "new Vehiculo(...)", solo crear sus hijas:
 * Auto, Moto y Camioneta.
 */
public abstract class Vehiculo implements Cotizable {

    private int id;
    private String patente;
    private String marca;
    private String modelo;
    private int anio;
    private Cliente cliente; // COLABORACION: un vehiculo conoce a su dueno

    protected Vehiculo(int id, String patente, String marca, String modelo, int anio, Cliente cliente) {
        this.id = id;
        this.patente = patente;
        this.marca = marca;
        this.modelo = modelo;
        this.anio = anio;
        this.cliente = cliente;
    }

    /** METODO ABSTRACTO: cada hija responde con su propio tipo. */
    public abstract String getTipo();

    /** METODO ABSTRACTO: cada hija describe el dato que la diferencia. */
    public abstract String getDetalle();

    /**
     * SOBRECARGA: mismo nombre que calcularCosto(int), pero con un
     * parametro mas. Primero aplica el ajuste del tipo y luego el descuento.
     */
    public int calcularCosto(int costoBase, int porcentajeDescuento) {
        int costo = calcularCosto(costoBase); // POLIMORFISMO: usa la version de la hija
        return costo - costo * porcentajeDescuento / 100;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPatente() {
        return patente;
    }

    public void setPatente(String patente) {
        this.patente = patente;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        this.anio = anio;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    @Override
    public String toString() {
        return patente + " - " + marca + " " + modelo;
    }
}
