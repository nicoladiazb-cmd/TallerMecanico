package cl.duoc.taller.repository;

import cl.duoc.taller.dao.CrudDAO;
import cl.duoc.taller.model.EstadoOrden;
import cl.duoc.taller.model.OrdenTrabajo;
import cl.duoc.taller.util.DatosException;

import java.util.Map;
import java.util.TreeMap;

/**
 * HERENCIA: es un Repository de ordenes que ademas revisa las reglas
 * del negocio y calcula el resumen.
 */
public class OrdenRepository extends Repository<OrdenTrabajo> {

    public OrdenRepository(CrudDAO<OrdenTrabajo> dao) {
        super(dao);
    }

    @Override
    public void agregar(OrdenTrabajo orden) throws DatosException {
        validarOrdenUnica(orden);
        super.agregar(orden);
    }

    @Override
    public void modificar(OrdenTrabajo original, OrdenTrabajo modificada) throws DatosException {
        if (!original.estaAbierta()) {
            throw new DatosException("La orden ya fue entregada y no se puede modificar.");
        }
        validarOrdenUnica(modificada);
        super.modificar(original, modificada);
    }

    /** REGLA DE NEGOCIO: un vehiculo no puede tener dos ordenes abiertas a la vez. */
    private void validarOrdenUnica(OrdenTrabajo nueva) throws DatosException {
        if (!nueva.estaAbierta()) {
            return;
        }
        for (OrdenTrabajo orden : getLista()) {
            boolean mismoVehiculo = orden.getVehiculo().getId() == nueva.getVehiculo().getId();
            boolean esOtraOrden = orden.getId() != nueva.getId();
            if (mismoVehiculo && esOtraOrden && orden.estaAbierta()) {
                throw new DatosException("El vehículo " + nueva.getVehiculo().getPatente()
                        + " ya tiene una orden abierta.");
            }
        }
    }

    public int contarPorEstado(EstadoOrden estado) {
        int cantidad = 0;
        for (OrdenTrabajo orden : getLista()) {
            if (orden.getEstado() == estado) {
                cantidad++;
            }
        }
        return cantidad;
    }

    /**
     * Suma lo facturado (ordenes entregadas) por tipo de vehiculo.
     * Usa un MAP porque se necesita asociar una clave (tipo) con un valor (total).
     */
    public Map<String, Integer> totalPorTipo() {
        Map<String, Integer> totales = new TreeMap<>();
        for (OrdenTrabajo orden : getLista()) {
            if (!orden.estaAbierta()) {
                String tipo = orden.getVehiculo().getTipo();
                totales.put(tipo, totales.getOrDefault(tipo, 0) + orden.getTotal());
            }
        }
        return totales;
    }
}
