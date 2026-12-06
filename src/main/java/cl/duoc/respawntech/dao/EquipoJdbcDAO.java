package cl.duoc.respawntech.dao;


import cl.duoc.respawntech.conexion.ConexionBD;
import cl.duoc.respawntech.model.Cliente;
import cl.duoc.respawntech.model.Consola;
import cl.duoc.respawntech.model.Control;
import cl.duoc.respawntech.model.EquipoGamer;
import cl.duoc.respawntech.model.PCGamer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class EquipoJdbcDAO implements EquipoDAO {

    @Override
    public List<EquipoGamer> obtenerTodos(List<Cliente> clientes) throws PersistenciaException {
        List<EquipoGamer> lista = new ArrayList<>();
        String sql = "SELECT * FROM equipo ORDER BY codigo";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String codigo = rs.getString("codigo");
                String rutCliente = rs.getString("rut_cliente");
                String tipo = rs.getString("tipo");
                String marca = rs.getString("marca");
                String modelo = rs.getString("modelo");
                int annio = rs.getInt("annio_compra");
                String falla = rs.getString("falla_reportada");
                String estado = rs.getString("estado");

                EquipoGamer equipo;
                if (Consola.TIPO.equals(tipo)) {
                    String generacion = rs.getString("generacion");
                    int almacenamiento = rs.getInt("almacenamiento");
                    equipo = new Consola(marca, modelo, annio, falla, estado, generacion, almacenamiento);
                } else if (PCGamer.TIPO.equals(tipo)) {
                    int potencia = rs.getInt("potencia_fuente");
                    String refrigeracion = rs.getString("refrigeracion");
                    equipo = new PCGamer(marca, modelo, annio, falla, estado, potencia, refrigeracion);
                } else {
                    String conectividad = rs.getString("conectividad");
                    int botones = rs.getInt("botones_danados");
                    equipo = new Control(marca, modelo, annio, falla, estado, conectividad, botones);
                }

                equipo.setCodigo(codigo);
                equipo.setEstado(estado);

                for (Cliente c : clientes) {
                    if (c.getRut().equals(rutCliente)) {
                        c.agregarEquipo(equipo);
                        break;
                    }
                }
                lista.add(equipo);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al cargar los equipos desde la base de datos.", e);
        }
        return lista;
    }

    @Override
    public String generarSiguienteCodigo(String prefijo) throws PersistenciaException {
        String sql = "SELECT codigo FROM equipo WHERE codigo LIKE ? ORDER BY codigo DESC LIMIT 1";
        int siguienteNumero = 1;

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, prefijo + "-%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String ultimoCodigo = rs.getString("codigo");
                    String parteNumerica = ultimoCodigo.substring(3);
                    siguienteNumero = Integer.parseInt(parteNumerica) + 1;
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al generar el código del equipo.", e);
        }
        return String.format("%s-%04d", prefijo, siguienteNumero);
    }

    @Override
    public int contarActivosPorTipo(String tipo) throws PersistenciaException {
        String sql = "SELECT COUNT(*) FROM equipo WHERE tipo = ? AND estado <> ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, tipo);
            ps.setString(2, EquipoGamer.ESTADO_ENTREGADO);
            return leerConteo(ps);

        } catch (SQLException e) {
            throw new PersistenciaException("Error al verificar la capacidad del taller.", e);
        }
    }

    @Override
    public void insertar(EquipoGamer equipo) throws PersistenciaException {
        String sql = "INSERT INTO equipo (codigo, rut_cliente, tipo, marca, modelo, annio_compra, " +
                "falla_reportada, estado, generacion, almacenamiento, potencia_fuente, " +
                "refrigeracion, conectividad, botones_danados) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, equipo.getCodigo());
            ps.setString(2, equipo.getCliente().getRut());
            ps.setString(3, equipo.getTipo());
            ps.setString(4, equipo.getMarca());
            ps.setString(5, equipo.getModelo());
            ps.setInt(6, equipo.getAnnioDeCompra());
            ps.setString(7, equipo.getFallaReportada());
            ps.setString(8, equipo.getEstado());

            if (equipo instanceof Consola c) {
                ps.setString(9, c.getGeneracion());
                ps.setInt(10, c.getAlmacenamiento());
                ps.setNull(11, Types.INTEGER);
                ps.setNull(12, Types.VARCHAR);
                ps.setNull(13, Types.VARCHAR);
                ps.setNull(14, Types.INTEGER);
            } else if (equipo instanceof PCGamer pc) {
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.INTEGER);
                ps.setInt(11, pc.getPotenciaFuente());
                ps.setString(12, pc.getRefrigeracion());
                ps.setNull(13, Types.VARCHAR);
                ps.setNull(14, Types.INTEGER);
            } else if (equipo instanceof Control ctrl) {
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.INTEGER);
                ps.setNull(12, Types.VARCHAR);
                ps.setString(13, ctrl.getConectividad());
                ps.setInt(14, ctrl.getBotonesDanados());
            }

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el equipo en la base de datos.", e);
        }
    }

    @Override
    public void actualizarEstado(String codigo, String nuevoEstado) throws PersistenciaException {
        String sql = "UPDATE equipo SET estado = ? WHERE codigo = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado);
            ps.setString(2, codigo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el estado del equipo.", e);
        }
    }

    @Override
    public void eliminar(String codigo) throws PersistenciaException {
        String sql = "DELETE FROM equipo WHERE codigo = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el equipo.", e);
        }
    }

    private int leerConteo(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
