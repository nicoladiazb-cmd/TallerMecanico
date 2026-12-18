package cl.duoc.taller.dao;

import cl.duoc.taller.model.Auto;
import cl.duoc.taller.model.Camioneta;
import cl.duoc.taller.model.Cliente;
import cl.duoc.taller.model.Moto;
import cl.duoc.taller.model.Vehiculo;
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

/**
 * DAO CONCRETO de vehiculos. Cada vehiculo ocupa dos tablas: "vehiculo"
 * (datos comunes) y la de su tipo (auto, moto o camioneta). Por eso al
 * guardar se usa una TRANSACCION: se guardan las dos filas o ninguna.
 */
public class VehiculoDAOMySQL implements CrudDAO<Vehiculo> {

    /** LEFT JOIN: trae al dueno y el dato propio de cada tipo (null si no es de ese tipo). */
    static final String SELECT_VEHICULO =
            "SELECT v.id_vehiculo, v.patente, v.marca, v.modelo, v.anio, "
            + "c.id_cliente, c.rut, c.nombre, c.telefono, "
            + "a.numero_puertas, m.cilindrada, k.capacidad_carga ";
    static final String JOIN_VEHICULO =
            "JOIN cliente c ON c.id_cliente = v.id_cliente "
            + "LEFT JOIN auto a ON a.id_vehiculo = v.id_vehiculo "
            + "LEFT JOIN moto m ON m.id_vehiculo = v.id_vehiculo "
            + "LEFT JOIN camioneta k ON k.id_vehiculo = v.id_vehiculo ";

    @Override
    public List<Vehiculo> listar() throws DatosException {
        String sql = SELECT_VEHICULO + "FROM vehiculo v " + JOIN_VEHICULO + "ORDER BY v.patente";
        List<Vehiculo> vehiculos = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                vehiculos.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new DatosException("No se pudieron cargar los vehículos. Revise que MySQL esté encendido.", e);
        }
        return vehiculos;
    }

    @Override
    public void insertar(Vehiculo v) throws DatosException {
        String sql = "INSERT INTO vehiculo (patente, marca, modelo, anio, id_cliente) VALUES (?, ?, ?, ?, ?)";
        Connection con = null;
        try {
            con = ConexionBD.obtenerConexion();
            con.setAutoCommit(false); // empieza la transaccion
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                asignarDatosComunes(ps, v);
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("No se inserto el vehiculo");
                }
                try (ResultSet claves = ps.getGeneratedKeys()) {
                    if (claves.next()) {
                        v.setId(claves.getInt(1));
                    }
                }
            }
            guardarDetalle(con, v, sqlInsertarDetalle(v));
            con.commit(); // confirma las dos filas juntas
        } catch (SQLIntegrityConstraintViolationException e) {
            deshacer(con);
            throw new DatosException("Ya existe un vehículo con la patente " + v.getPatente() + ".", e);
        } catch (SQLException e) {
            deshacer(con);
            throw new DatosException("Error de base de datos al guardar el vehículo.", e);
        } finally {
            ConexionBD.cerrarConexion(con); // se ejecuta siempre, haya error o no
        }
    }

    @Override
    public void actualizar(Vehiculo v) throws DatosException {
        String sql = "UPDATE vehiculo SET patente = ?, marca = ?, modelo = ?, anio = ?, id_cliente = ? "
                + "WHERE id_vehiculo = ?";
        Connection con = null;
        try {
            con = ConexionBD.obtenerConexion();
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                asignarDatosComunes(ps, v);
                ps.setInt(6, v.getId());
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("El vehiculo ya no existe");
                }
            }
            guardarDetalle(con, v, sqlActualizarDetalle(v));
            con.commit();
        } catch (SQLIntegrityConstraintViolationException e) {
            deshacer(con);
            throw new DatosException("Ya existe un vehículo con la patente " + v.getPatente() + ".", e);
        } catch (SQLException e) {
            deshacer(con);
            throw new DatosException("Error de base de datos al modificar el vehículo.", e);
        } finally {
            ConexionBD.cerrarConexion(con);
        }
    }

    /** Al borrar el vehiculo, su fila en auto/moto/camioneta se borra sola (ON DELETE CASCADE). */
    @Override
    public void eliminar(int id) throws DatosException {
        String sql = "DELETE FROM vehiculo WHERE id_vehiculo = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new DatosException("El vehículo ya no existe en la base de datos.");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DatosException("No se puede eliminar: el vehículo tiene órdenes de trabajo.", e);
        } catch (SQLException e) {
            throw new DatosException("Error de base de datos al eliminar el vehículo.", e);
        }
    }

    /**
     * Convierte una fila en el objeto hijo que corresponda.
     * Es static para que OrdenDAOMySQL tambien pueda usarlo.
     */
    static Vehiculo mapear(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(rs.getInt("id_cliente"), rs.getString("rut"),
                rs.getString("nombre"), rs.getString("telefono"));
        int id = rs.getInt("id_vehiculo");
        String patente = rs.getString("patente");
        String marca = rs.getString("marca");
        String modelo = rs.getString("modelo");
        int anio = rs.getInt("anio");

        if (rs.getObject("numero_puertas") != null) {
            return new Auto(id, patente, marca, modelo, anio, cliente, rs.getInt("numero_puertas"));
        }
        if (rs.getObject("cilindrada") != null) {
            return new Moto(id, patente, marca, modelo, anio, cliente, rs.getInt("cilindrada"));
        }
        return new Camioneta(id, patente, marca, modelo, anio, cliente, rs.getInt("capacidad_carga"));
    }

    private void asignarDatosComunes(PreparedStatement ps, Vehiculo v) throws SQLException {
        ps.setString(1, v.getPatente());
        ps.setString(2, v.getMarca());
        ps.setString(3, v.getModelo());
        ps.setInt(4, v.getAnio());
        ps.setInt(5, v.getCliente().getId());
    }

    private String sqlInsertarDetalle(Vehiculo v) {
        if (v instanceof Auto) {
            return "INSERT INTO auto (numero_puertas, id_vehiculo) VALUES (?, ?)";
        }
        if (v instanceof Moto) {
            return "INSERT INTO moto (cilindrada, id_vehiculo) VALUES (?, ?)";
        }
        return "INSERT INTO camioneta (capacidad_carga, id_vehiculo) VALUES (?, ?)";
    }

    private String sqlActualizarDetalle(Vehiculo v) {
        if (v instanceof Auto) {
            return "UPDATE auto SET numero_puertas = ? WHERE id_vehiculo = ?";
        }
        if (v instanceof Moto) {
            return "UPDATE moto SET cilindrada = ? WHERE id_vehiculo = ?";
        }
        return "UPDATE camioneta SET capacidad_carga = ? WHERE id_vehiculo = ?";
    }

    private void guardarDetalle(Connection con, Vehiculo v, String sql) throws SQLException {
        int dato;
        if (v instanceof Auto) {
            dato = ((Auto) v).getNumeroPuertas();
        } else if (v instanceof Moto) {
            dato = ((Moto) v).getCilindrada();
        } else {
            dato = ((Camioneta) v).getCapacidadCarga();
        }
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, dato);
            ps.setInt(2, v.getId());
            if (ps.executeUpdate() == 0) {
                throw new SQLException("No se guardo el detalle del vehiculo");
            }
        }
    }

    /** ROLLBACK: deja la base como estaba antes de empezar la transaccion. */
    private void deshacer(Connection con) {
        if (con != null) {
            try {
                con.rollback();
            } catch (SQLException e) {
                System.err.println("No se pudo deshacer la transaccion: " + e.getMessage());
            }
        }
    }
}
