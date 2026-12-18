package cl.duoc.taller.dao;

import cl.duoc.taller.model.Cliente;
import cl.duoc.taller.util.ConexionBD;
import cl.duoc.taller.util.DatosException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** DAO CONCRETO: cumple el contrato CrudDAO usando MySQL. */
public class ClienteDAOMySQL implements CrudDAO<Cliente> {

    @Override
    public List<Cliente> listar() throws DatosException {
        String sql = "SELECT id_cliente, rut, nombre, telefono FROM cliente ORDER BY nombre";
        List<Cliente> clientes = new ArrayList<>();
        // try-with-resources: cierra solo la conexion, la sentencia y el resultado
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) { // cada fila se transforma en un objeto Cliente
                clientes.add(new Cliente(rs.getInt("id_cliente"), rs.getString("rut"),
                        rs.getString("nombre"), rs.getString("telefono")));
            }
        } catch (SQLException e) {
            throw new DatosException("No se pudieron cargar los clientes. Revise que MySQL esté encendido.", e);
        }
        return clientes;
    }

    @Override
    public void insertar(Cliente cliente) throws DatosException {
        // Los ? son parametros: evitan la inyeccion SQL
        String sql = "INSERT INTO cliente (rut, nombre, telefono) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            if (ps.executeUpdate() == 0) { // filas afectadas
                throw new DatosException("El cliente no se guardó.");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    cliente.setId(claves.getInt(1));
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) { // rut repetido (UNIQUE)
            throw new DatosException("Ya existe un cliente con el RUT " + cliente.getRut() + ".", e);
        } catch (SQLException e) {
            throw new DatosException("Error de base de datos al guardar el cliente.", e);
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws DatosException {
        String sql = "UPDATE cliente SET rut = ?, nombre = ?, telefono = ? WHERE id_cliente = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            ps.setInt(4, cliente.getId());
            if (ps.executeUpdate() == 0) {
                throw new DatosException("El cliente ya no existe en la base de datos.");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DatosException("Ya existe un cliente con el RUT " + cliente.getRut() + ".", e);
        } catch (SQLException e) {
            throw new DatosException("Error de base de datos al modificar el cliente.", e);
        }
    }

    @Override
    public void eliminar(int id) throws DatosException {
        String sql = "DELETE FROM cliente WHERE id_cliente = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new DatosException("El cliente ya no existe en la base de datos.");
            }
        } catch (SQLIntegrityConstraintViolationException e) { // lo protege la clave foranea
            throw new DatosException("No se puede eliminar: el cliente tiene vehículos registrados.", e);
        } catch (SQLException e) {
            throw new DatosException("Error de base de datos al eliminar el cliente.", e);
        }
    }
}
