package cl.duoc.fuerzafit.dao;

import cl.duoc.fuerzafit.conexion.ConexionBD;
import cl.duoc.fuerzafit.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlanMysqlDAO implements PlanDAO {

    private static final int MAX_PLANES_POR_SOCIO = 3;

    @Override
    public List<PlanEntrenamiento> listarTodos() {
        String sql = """
                SELECT p.codigo, p.tipo_plan, p.nombre_plan, p.duracion_semanas, p.precio_base, p.estado,
                       p.sesiones_semanales, p.zona_asignada, p.horas_seguimiento, p.modalidad_control,
                       p.dias_presenciales, p.porcentaje_remoto,
                       s.id_socio, s.rut, s.nombre_completo, s.correo, s.telefono
                FROM plan_entrenamiento p
                INNER JOIN socio s ON p.id_socio = s.id_socio
                ORDER BY p.codigo
                """;
        List<PlanEntrenamiento> planes = new ArrayList<>();

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                planes.add(mapearPlan(rs));
            }
            return planes;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar planes de entrenamiento.", e);
        }
    }

    @Override
    public List<PlanEntrenamiento> buscarPorFiltro(String texto) {
        String filtro = (texto == null) ? "" : texto.trim();
        if (filtro.isEmpty()) {
            return listarTodos();
        }

        String sql = """
                SELECT p.codigo, p.tipo_plan, p.nombre_plan, p.duracion_semanas, p.precio_base, p.estado,
                       p.sesiones_semanales, p.zona_asignada, p.horas_seguimiento, p.modalidad_control,
                       p.dias_presenciales, p.porcentaje_remoto,
                       s.id_socio, s.rut, s.nombre_completo, s.correo, s.telefono
                FROM plan_entrenamiento p
                INNER JOIN socio s ON p.id_socio = s.id_socio
                WHERE p.codigo LIKE ?
                   OR p.nombre_plan LIKE ?
                   OR p.tipo_plan LIKE ?
                   OR p.estado LIKE ?
                   OR s.nombre_completo LIKE ?
                   OR s.rut LIKE ?
                ORDER BY p.codigo
                """;
        String patron = "%" + filtro + "%";
        List<PlanEntrenamiento> resultados = new ArrayList<>();

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            for (int i = 1; i <= 6; i++) {
                ps.setString(i, patron);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultados.add(mapearPlan(rs));
                }
            }
            return resultados;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al filtrar planes de entrenamiento.", e);
        }
    }

    @Override
    public PlanEntrenamiento buscarPorCodigo(String codigo) {
        String sql = """
                SELECT p.codigo, p.tipo_plan, p.nombre_plan, p.duracion_semanas, p.precio_base, p.estado,
                       p.sesiones_semanales, p.zona_asignada, p.horas_seguimiento, p.modalidad_control,
                       p.dias_presenciales, p.porcentaje_remoto,
                       s.id_socio, s.rut, s.nombre_completo, s.correo, s.telefono
                FROM plan_entrenamiento p
                INNER JOIN socio s ON p.id_socio = s.id_socio
                WHERE p.codigo = ?
                """;

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearPlan(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar plan por código.", e);
        }
    }

    @Override
    public void insertar(PlanEntrenamiento plan) {
        if (buscarPorCodigo(plan.getCodigo()) != null) {
            throw new ValidacionException("Ya existe un plan registrado con el código " + plan.getCodigo() + ".");
        }

        int cantidadSocio = contarPlanesPorSocio(plan.getSocio().getIdSocio());
        if (cantidadSocio >= MAX_PLANES_POR_SOCIO) {
            throw new ValidacionException("El socio ya alcanzó el máximo de " + MAX_PLANES_POR_SOCIO + " planes registrados.");
        }

        if (plan.getEstado() == EstadoPlan.EN_EJECUCION) {
            validarTopeActivos(plan.getTipoPlan(), null);
        }

        String sql = """
                INSERT INTO plan_entrenamiento (
                    codigo, id_socio, tipo_plan, nombre_plan, duracion_semanas, precio_base, estado,
                    sesiones_semanales, zona_asignada, horas_seguimiento, modalidad_control,
                    dias_presenciales, porcentaje_remoto
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            rellenarParametrosPlan(ps, plan, true);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar el plan en MySQL.", e);
        }
    }

    @Override
    public void actualizar(PlanEntrenamiento plan) {
        PlanEntrenamiento actual = buscarPorCodigo(plan.getCodigo());
        if (actual == null) {
            throw new ValidacionException("No existe un plan con el código " + plan.getCodigo() + " para actualizar.");
        }

        if (actual.getSocio().getIdSocio() != plan.getSocio().getIdSocio()) {
            int cantidadNuevoSocio = contarPlanesPorSocio(plan.getSocio().getIdSocio());
            if (cantidadNuevoSocio >= MAX_PLANES_POR_SOCIO) {
                throw new ValidacionException("El socio seleccionado ya alcanzó el máximo de " + MAX_PLANES_POR_SOCIO + " planes.");
            }
        }

        if (plan.getEstado() == EstadoPlan.EN_EJECUCION && actual.getEstado() != EstadoPlan.EN_EJECUCION) {
            validarTopeActivos(plan.getTipoPlan(), plan.getCodigo());
        }

        String sql = """
                UPDATE plan_entrenamiento
                SET id_socio = ?,
                    tipo_plan = ?,
                    nombre_plan = ?,
                    duracion_semanas = ?,
                    precio_base = ?,
                    estado = ?,
                    sesiones_semanales = ?,
                    zona_asignada = ?,
                    horas_seguimiento = ?,
                    modalidad_control = ?,
                    dias_presenciales = ?,
                    porcentaje_remoto = ?
                WHERE codigo = ?
                """;

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, plan.getSocio().getIdSocio());
            ps.setString(2, plan.getTipoPlan());
            ps.setString(3, plan.getNombrePlan());
            ps.setInt(4, plan.getDuracionSemanas());
            ps.setDouble(5, plan.getPrecioBase());
            ps.setString(6, plan.getEstado().getEtiqueta());
            asignarCamposEspecificos(ps, plan, 7);
            ps.setString(13, plan.getCodigo());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el plan en MySQL.", e);
        }
    }

    @Override
    public void cambiarEstado(String codigo, EstadoPlan nuevoEstado) {
        PlanEntrenamiento plan = buscarPorCodigo(codigo);
        if (plan == null) {
            throw new ValidacionException("No se encontró el plan con código " + codigo + ".");
        }

        EstadoPlan estadoActual = plan.getEstado();
        if (estadoActual == EstadoPlan.FINALIZADO) {
            throw new ValidacionException("Un plan Finalizado no puede cambiar de estado.");
        }
        if (estadoActual == nuevoEstado) {
            return;
        }

        if (nuevoEstado == EstadoPlan.EN_EJECUCION) {
            validarTopeActivos(plan.getTipoPlan(), codigo);
        }

        String sql = "UPDATE plan_entrenamiento SET estado = ? WHERE codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado.getEtiqueta());
            ps.setString(2, codigo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al cambiar el estado del plan.", e);
        }
    }

    @Override
    public void eliminar(String codigo) {
        String sql = "DELETE FROM plan_entrenamiento WHERE codigo = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new ValidacionException("No existe un plan con el código " + codigo + " para eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el plan de MySQL.", e);
        }
    }

    @Override
    public int contarPlanesPorSocio(int idSocio) {
        String sql = "SELECT COUNT(*) FROM plan_entrenamiento WHERE id_socio = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idSocio);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar planes del socio.", e);
        }
    }

    @Override
    public int contarActivosPorTipo(String tipoPlan) {
        String sql = "SELECT COUNT(*) FROM plan_entrenamiento WHERE tipo_plan = ? AND estado = 'En ejecución'";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tipoPlan);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al contar planes activos por tipo.", e);
        }
    }

    private void validarTopeActivos(String tipoPlan, String codigoExcluir) {
        int limite = switch (tipoPlan) {
            case "PRESENCIAL" -> 15;
            case "ONLINE" -> 20;
            case "MIXTO" -> 10;
            default -> throw new ValidacionException("Tipo de plan no soportado: " + tipoPlan);
        };

        String sql = (codigoExcluir == null)
                ? "SELECT COUNT(*) FROM plan_entrenamiento WHERE tipo_plan = ? AND estado = 'En ejecución'"
                : "SELECT COUNT(*) FROM plan_entrenamiento WHERE tipo_plan = ? AND estado = 'En ejecución' AND codigo <> ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tipoPlan);
            if (codigoExcluir != null) {
                ps.setString(2, codigoExcluir);
            }

            try (ResultSet rs = ps.executeQuery()) {
                int activos = rs.next() ? rs.getInt(1) : 0;
                if (activos >= limite) {
                    throw new ValidacionException(
                            "Se alcanzó el límite máximo de " + limite + " planes 'En ejecución' para el tipo " + tipoPlan + "."
                    );
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al validar el tope de planes activos.", e);
        }
    }

    private void rellenarParametrosPlan(PreparedStatement ps, PlanEntrenamiento plan, boolean incluirCodigoAlInicio) throws SQLException {
        int idx = 1;
        if (incluirCodigoAlInicio) {
            ps.setString(idx++, plan.getCodigo());
        }
        ps.setInt(idx++, plan.getSocio().getIdSocio());
        ps.setString(idx++, plan.getTipoPlan());
        ps.setString(idx++, plan.getNombrePlan());
        ps.setInt(idx++, plan.getDuracionSemanas());
        ps.setDouble(idx++, plan.getPrecioBase());
        ps.setString(idx++, plan.getEstado().getEtiqueta());
        asignarCamposEspecificos(ps, plan, idx);
    }

    private void asignarCamposEspecificos(PreparedStatement ps, PlanEntrenamiento plan, int inicio) throws SQLException {
        ps.setNull(inicio, Types.INTEGER);
        ps.setNull(inicio + 1, Types.VARCHAR);
        ps.setNull(inicio + 2, Types.INTEGER);
        ps.setNull(inicio + 3, Types.VARCHAR);
        ps.setNull(inicio + 4, Types.INTEGER);
        ps.setNull(inicio + 5, Types.INTEGER);

        if (plan instanceof PlanPresencial presencial) {
            ps.setInt(inicio, presencial.getSesionesSemanales());
            ps.setString(inicio + 1, presencial.getZonaAsignada());
        } else if (plan instanceof PlanOnline online) {
            ps.setInt(inicio + 2, online.getHorasSeguimiento());
            ps.setString(inicio + 3, online.getModalidadControl());
        } else if (plan instanceof PlanMixto mixto) {
            ps.setInt(inicio + 4, mixto.getDiasPresenciales());
            ps.setInt(inicio + 5, mixto.getPorcentajeRemoto());
        }
    }

    private PlanEntrenamiento mapearPlan(ResultSet rs) throws SQLException {
        Socio socio = new Socio(
                rs.getInt("id_socio"),
                rs.getString("rut"),
                rs.getString("nombre_completo"),
                rs.getString("correo"),
                rs.getString("telefono")
        );

        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo_plan");
        String nombre = rs.getString("nombre_plan");
        int duracion = rs.getInt("duracion_semanas");
        double precioBase = rs.getDouble("precio_base");
        EstadoPlan estado = EstadoPlan.desdeEtiqueta(rs.getString("estado"));

        return switch (tipo) {
            case "PRESENCIAL" -> new PlanPresencial(
                    codigo, socio, nombre, duracion, precioBase, estado,
                    rs.getInt("sesiones_semanales"),
                    rs.getString("zona_asignada")
            );
            case "ONLINE" -> new PlanOnline(
                    codigo, socio, nombre, duracion, precioBase, estado,
                    rs.getInt("horas_seguimiento"),
                    rs.getString("modalidad_control")
            );
            case "MIXTO" -> new PlanMixto(
                    codigo, socio, nombre, duracion, precioBase, estado,
                    rs.getInt("dias_presenciales"),
                    rs.getInt("porcentaje_remoto")
            );
            default -> throw new PersistenciaException("Tipo de plan desconocido en BD: " + tipo);
        };
    }
}