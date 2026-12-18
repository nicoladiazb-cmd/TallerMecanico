package cl.duoc.taller.model;

import java.time.LocalDate;

/** Trabajo que el taller le hace a un vehiculo. */
public class OrdenTrabajo {

    private int id;
    private LocalDate fecha;
    private String descripcion;
    private int costoBase;
    private int descuento; // porcentaje, de 0 a 50
    private EstadoOrden estado;
    private Vehiculo vehiculo; // COLABORACION: puede ser Auto, Moto o Camioneta

    public OrdenTrabajo(int id, LocalDate fecha, String descripcion, int costoBase,
                        int descuento, EstadoOrden estado, Vehiculo vehiculo) {
        this.id = id;
        this.fecha = fecha;
        this.descripcion = descripcion;
        this.costoBase = costoBase;
        this.descuento = descuento;
        this.estado = estado;
        this.vehiculo = vehiculo;
    }

    /**
     * POLIMORFISMO: la orden no pregunta que tipo de vehiculo es.
     * Java ejecuta solo el calcularCosto() que corresponda.
     */
    public int getTotal() {
        return vehiculo.calcularCosto(costoBase, descuento);
    }

    /** Una orden esta abierta mientras no se haya entregado el vehiculo. */
    public boolean estaAbierta() {
        return estado != EstadoOrden.ENTREGADA;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getCostoBase() {
        return costoBase;
    }

    public void setCostoBase(int costoBase) {
        this.costoBase = costoBase;
    }

    public int getDescuento() {
        return descuento;
    }

    public void setDescuento(int descuento) {
        this.descuento = descuento;
    }

    public EstadoOrden getEstado() {
        return estado;
    }

    public void setEstado(EstadoOrden estado) {
        this.estado = estado;
    }

    public Vehiculo getVehiculo() {
        return vehiculo;
    }

    public void setVehiculo(Vehiculo vehiculo) {
        this.vehiculo = vehiculo;
    }
}
