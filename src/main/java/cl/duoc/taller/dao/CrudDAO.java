package cl.duoc.taller.dao;

import cl.duoc.taller.util.DatosException;

import java.util.List;

/**
 * INTERFAZ DAO: el contrato de acceso a datos. Dice QUE se puede hacer,
 * pero no COMO. La T es un tipo generico: puede ser Cliente, Vehiculo u OrdenTrabajo.
 */
public interface CrudDAO<T> {

    List<T> listar() throws DatosException;

    /** Guarda el objeto y le asigna el id que genero la base de datos. */
    void insertar(T objeto) throws DatosException;

    void actualizar(T objeto) throws DatosException;

    void eliminar(int id) throws DatosException;
}
