package cl.duoc.taller.repository;

import cl.duoc.taller.dao.CrudDAO;
import cl.duoc.taller.util.DatosException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * REPOSITORY: centraliza las operaciones sobre los datos. Es lo unico que
 * usan los controladores. Solo conoce la INTERFAZ CrudDAO, nunca la clase
 * de MySQL, asi que se podria cambiar de base de datos sin tocar esta clase.
 */
public class Repository<T> {

    private final CrudDAO<T> dao;

    /** COLECCION OBSERVABLE: cuando cambia, la tabla de la pantalla se actualiza sola. */
    private final ObservableList<T> lista = FXCollections.observableArrayList();

    /** INYECCION DE DEPENDENCIA: el DAO llega desde afuera, no se crea aqui. */
    public Repository(CrudDAO<T> dao) {
        this.dao = dao;
    }

    /** Trae todo desde la base de datos a la lista. */
    public void cargar() throws DatosException {
        lista.setAll(dao.listar());
    }

    public ObservableList<T> getLista() {
        return lista;
    }

    // En estos tres metodos primero se guarda en la base. Si falla, se lanza
    // la excepcion y la lista no cambia: la pantalla nunca muestra algo falso.

    public void agregar(T objeto) throws DatosException {
        dao.insertar(objeto);
        lista.add(objeto);
    }

    public void modificar(T original, T modificado) throws DatosException {
        dao.actualizar(modificado);
        lista.set(lista.indexOf(original), modificado);
    }

    public void eliminar(T objeto, int id) throws DatosException {
        dao.eliminar(id);
        lista.remove(objeto);
    }
}
