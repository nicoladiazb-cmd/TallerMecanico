package cl.duoc.taller.repository;

import cl.duoc.taller.dao.ClienteDAOMySQL;
import cl.duoc.taller.dao.OrdenDAOMySQL;
import cl.duoc.taller.dao.VehiculoDAOMySQL;
import cl.duoc.taller.model.Cliente;
import cl.duoc.taller.model.Vehiculo;

/**
 * Punto unico donde se arman los repositorios y se les inyecta su DAO.
 * Es el unico lugar donde se elige MySQL: los controladores piden el
 * repositorio aqui y comparten siempre el mismo.
 */
public final class Repositorios {

    private static final Repository<Cliente> CLIENTES = new Repository<>(new ClienteDAOMySQL());
    private static final Repository<Vehiculo> VEHICULOS = new Repository<>(new VehiculoDAOMySQL());
    private static final OrdenRepository ORDENES = new OrdenRepository(new OrdenDAOMySQL());

    private Repositorios() {
    }

    public static Repository<Cliente> clientes() {
        return CLIENTES;
    }

    public static Repository<Vehiculo> vehiculos() {
        return VEHICULOS;
    }

    public static OrdenRepository ordenes() {
        return ORDENES;
    }
}
