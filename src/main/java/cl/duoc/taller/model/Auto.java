package cl.duoc.taller.model;

/** HERENCIA: Auto es un Vehiculo y agrega su numero de puertas. */
public class Auto extends Vehiculo {

    private int numeroPuertas;

    public Auto(int id, String patente, String marca, String modelo, int anio,
                Cliente cliente, int numeroPuertas) {
        super(id, patente, marca, modelo, anio, cliente); // constructor del padre
        this.numeroPuertas = numeroPuertas;
    }

    @Override
    public String getTipo() {
        return "Auto";
    }

    @Override
    public String getDetalle() {
        return numeroPuertas + " puertas";
    }

    /** POLIMORFISMO: el auto paga el costo base, sin ajustes. */
    @Override
    public int calcularCosto(int costoBase) {
        return costoBase;
    }

    public int getNumeroPuertas() {
        return numeroPuertas;
    }

    public void setNumeroPuertas(int numeroPuertas) {
        this.numeroPuertas = numeroPuertas;
    }
}
