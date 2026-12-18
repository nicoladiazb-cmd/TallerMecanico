package cl.duoc.taller.dao;

import cl.duoc.taller.model.EstadoOrden;
import cl.duoc.taller.model.OrdenTrabajo;
import cl.duoc.taller.util.ConexionBD;
import cl.duoc.taller.util.DatosException;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** DAO CONCRETO de ordenes de trabajo. */
public class OrdenDAOMySQL implements CrudDAO<OrdenTrabajo> {

    @Override
    public List<OrdenTrabajo> listar() throws DatosException {
        String sql = VehiculoDAOMySQL.SELECT_VEHICULO
                + ", o.id_orden, o.fecha, o.descripcion, o.costo_base, o.descuento, o.estado "
                + "FROM orden_trabajo o JOIN vehiculo v ON v.id_vehiculo = o.id_vehiculo "
                + VehiculoDAOMySQL.JOIN_VEHICULO
                + "ORDER BY o.fecha DESC, o.id_orden DESC";
        List<OrdenTrabajo> ordenes = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ordenes.add(new OrdenTrabajo(rs.getInt("id_orden"), rs.getDate("fecha").toLocalDate(),
                        rs.getString("descripcion"), rs.getInt("costo_base"), rs.getInt("descuento"),
                        EstadoOrden.valueOf(rs.getString("estado")), VehiculoDAOMySQL.mapear(rs)));
            }
        } catch (SQLException e) {
            throw new DatosException("No se pudieron cargar las órdenes. Revise que MySQL esté encendido.", e);
        }
        return ordenes;
    }

    @Override
    public void insertar(OrdenTrabajo orden) throws DatosException {
        String sql = "INSERT INTO orden_trabajo (fecha, descripcion, costo_base, descuento, estado, id_vehiculo) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            asignarDatos(ps, orden);
            if (ps.executeUpdate() == 0) {
                throw new DatosException("La orden no se guardó.");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    orden.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new DatosException("Error de base de datos al guardar la orden.", e);
        }
    }

    @Override
    public void actualizar(OrdenTrabajo orden) throws DatosException {
        String sql = "UPDATE orden_trabajo SET fecha = ?, descripcion = ?, costo_base = ?, descuento = ?, "
                + "estado = ?, id_vehiculo = ? WHERE id_orden = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            asignarDatos(ps, orden);
            ps.setInt(7, orden.getId());
            if (ps.executeUpdate() == 0) {
                throw new DatosException("La orden ya no existe en la base de datos.");
            }
        } catch (SQLException e) {
            throw new DatosException("Error de base de datos al modificar la orden.", e);
        }
    }

    @Override
    public void eliminar(int id) throws DatosException {
        String sql = "DELETE FROM orden_trabajo WHERE id_orden = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new DatosException("La orden ya no existe en la base de datos.");
            }
        } catch (SQLException e) {
            throw new DatosException("Error de base de datos al eliminar la orden.", e);
        }
    }

    private void asignarDatos(PreparedStatement ps, OrdenTrabajo orden) throws SQLException {
        ps.setDate(1, Date.valueOf(orden.getFecha()));
        ps.setString(2, orden.getDescripcion());
        ps.setInt(3, orden.getCostoBase());
        ps.setInt(4, orden.getDescuento());
        ps.setString(5, orden.getEstado().name());
        ps.setInt(6, orden.getVehiculo().getId());
    }
}
