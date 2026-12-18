package cl.duoc.taller.model;

/** HERENCIA: Camioneta es un Vehiculo y agrega su capacidad de carga en kilos. */
public class Camioneta extends Vehiculo {

    private int capacidadCarga;

    public Camioneta(int id, String patente, String marca, String modelo, int anio,
                     Cliente cliente, int capacidadCarga) {
        super(id, patente, marca, modelo, anio, cliente); // constructor del padre
        this.capacidadCarga = capacidadCarga;
    }

    @Override
    public String getTipo() {
        return "Camioneta";
    }

    @Override
    public String getDetalle() {
        return capacidadCarga + " kg de carga";
    }

    /** POLIMORFISMO: la camioneta paga recargo, mayor si carga mas de 1000 kg. */
    @Override
    public int calcularCosto(int costoBase) {
        if (capacidadCarga > 1000) {
            return costoBase + costoBase * 25 / 100;
        }
        return costoBase + costoBase * 15 / 100;
    }

    public int getCapacidadCarga() {
        return capacidadCarga;
    }

    public void setCapacidadCarga(int capacidadCarga) {
        this.capacidadCarga = capacidadCarga;
    }
}
