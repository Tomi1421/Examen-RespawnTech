package cl.duoc.respawntech.dao;

import cl.duoc.respawntech.conexion.ConexionBD;
import cl.duoc.respawntech.model.Cliente;
import cl.duoc.respawntech.model.EquipoGamer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteJdbcDAO implements ClienteDAO {

    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, telefono FROM cliente ORDER BY nombre_completo";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String rut = rs.getString("rut");
                String nombre = rs.getString("nombre_completo");
                String telefono = rs.getString("telefono");
                lista.add(new Cliente(rut, nombre, telefono));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener los clientes desde la base de datos.", e);
        }
        return lista;
    }

    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {
        String sql = "INSERT INTO cliente (rut, nombre_completo, telefono) VALUES (?, ?, ?)";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el cliente (verifique que el RUT no exista).", e);
        }
    }

    @Override
    public void actualizar(Cliente cliente) throws PersistenciaException {
        String sql = "UPDATE cliente SET nombre_completo = ?, telefono = ? WHERE rut = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cliente.getNombreCompleto());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getRut());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se encontró el cliente con RUT " + cliente.getRut() + ".");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar los datos del cliente.", e);
        }
    }

    @Override
    public void eliminar(String rut) throws PersistenciaException {
        if (contarEquipos(rut) > 0) {
            throw new PersistenciaException(
                    "No se puede eliminar el cliente porque aún tiene equipos activos en el taller.");
        }

        String sqlEliminarEquipos = "DELETE FROM equipo WHERE rut_cliente = ?";
        String sqlEliminarCliente = "DELETE FROM cliente WHERE rut = ?";

        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);

            try (PreparedStatement psEquipos = con.prepareStatement(sqlEliminarEquipos);
                 PreparedStatement psCliente = con.prepareStatement(sqlEliminarCliente)) {

                psEquipos.setString(1, rut);
                psEquipos.executeUpdate();

                psCliente.setString(1, rut);
                psCliente.executeUpdate();

                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el cliente y su historial de equipos.", e);
        }
    }

    @Override
    public int contarEquipos(String rut) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM equipo WHERE rut_cliente = ? AND estado <> ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, rut);
            ps.setString(2, EquipoGamer.ESTADO_ENTREGADO);
            return leerConteo(ps);

        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar los equipos activos del cliente.", e);
        }
    }

    private int leerConteo(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
