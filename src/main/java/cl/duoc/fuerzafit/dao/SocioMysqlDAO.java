package cl.duoc.fuerzafit.dao;

import cl.duoc.fuerzafit.conexion.ConexionBD;
import cl.duoc.fuerzafit.model.Socio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SocioMysqlDAO implements SocioDAO {

    @Override
    public List<Socio> listarTodos() {
        String sql = "SELECT id_socio, rut, nombre_completo, correo, telefono FROM socio ORDER BY nombre_completo";
        List<Socio> socios = new ArrayList<>();

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                socios.add(mapearSocio(rs));
            }
            return socios;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar socios desde MySQL.", e);
        }
    }

    @Override
    public Socio buscarPorId(int idSocio) {
        String sql = "SELECT id_socio, rut, nombre_completo, correo, telefono FROM socio WHERE id_socio = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idSocio);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearSocio(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar socio por ID.", e);
        }
    }

    @Override
    public Socio buscarPorRut(String rut) {
        String sql = "SELECT id_socio, rut, nombre_completo, correo, telefono FROM socio WHERE rut = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearSocio(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar socio por RUT.", e);
        }
    }

    @Override
    public void insertar(Socio socio) {
        String sql = "INSERT INTO socio (rut, nombre_completo, correo, telefono) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, socio.getRut());
            ps.setString(2, socio.getNombreCompleto());
            ps.setString(3, socio.getCorreo());
            ps.setString(4, socio.getTelefono());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al registrar socio en MySQL.", e);
        }
    }

    private Socio mapearSocio(ResultSet rs) throws SQLException {
        return new Socio(
                rs.getInt("id_socio"),
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("correo"),
                rs.getString("telefono")
        );
    }
}