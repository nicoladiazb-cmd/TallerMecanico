package cl.duoc.taller.model;

/**
 * INTERFAZ: un contrato. Toda clase que la implemente esta obligada
 * a saber calcular el costo de un servicio.
 */
public interface Cotizable {

    /**
     * @param costoBase valor del trabajo antes de ajustes
     * @return costo ajustado segun el tipo de vehiculo
     */
    int calcularCosto(int costoBase);
}
