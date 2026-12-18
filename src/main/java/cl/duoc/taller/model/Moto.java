package cl.duoc.taller.model;

/** HERENCIA: Moto es un Vehiculo y agrega su cilindrada. */
public class Moto extends Vehiculo {

    private int cilindrada;

    public Moto(int id, String patente, String marca, String modelo, int anio,
                Cliente cliente, int cilindrada) {
        super(id, patente, marca, modelo, anio, cliente); // constructor del padre
        this.cilindrada = cilindrada;
    }

    @Override
    public String getTipo() {
        return "Moto";
    }

    @Override
    public String getDetalle() {
        return cilindrada + " cc";
    }

    /** POLIMORFISMO: la moto paga un 10% menos que el costo base. */
    @Override
    public int calcularCosto(int costoBase) {
        return costoBase - costoBase * 10 / 100;
    }

    public int getCilindrada() {
        return cilindrada;
    }

    public void setCilindrada(int cilindrada) {
        this.cilindrada = cilindrada;
    }
}
