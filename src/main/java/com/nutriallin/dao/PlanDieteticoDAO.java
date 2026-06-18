package com.nutriallin.dao;

import com.nutriallin.modelo.PlanDietetico;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

// Guarda y consulta los planes dieteticos asociados a cada consulta
public class PlanDieteticoDAO {

    private static final Logger logger = Logger.getLogger(PlanDieteticoDAO.class.getName());

    // Guarda una receta dentro del plan de una consulta
    public boolean guardar(PlanDietetico plan) {
        String sql = """
                    INSERT INTO plan_dietetico (paciente_id, consulta_id, receta_id, dia_semana, tipo_comida)
                    VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, plan.getPacienteId());
            ps.setInt(2, plan.getConsultaId());
            ps.setInt(3, plan.getRecetaId());
            ps.setString(4, plan.getDiaSemana());
            ps.setString(5, plan.getTipoComida());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            logger.warning("Error al guardar plan dietetico");
            e.printStackTrace();
        }

        return false;
    }

    // Comprueba si una receta ya esta puesta en esa comida
    public boolean existeEnConsulta(int consultaId, int recetaId, String diaSemana, String tipoComida) {
        String sql = """
                    SELECT COUNT(*) AS total
                    FROM plan_dietetico
                    WHERE consulta_id = ?
                      AND receta_id = ?
                      AND dia_semana = ?
                      AND tipo_comida = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, consultaId);
            ps.setInt(2, recetaId);
            ps.setString(3, diaSemana);
            ps.setString(4, tipoComida);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total") > 0;
                }
            }

        } catch (SQLException e) {
            logger.warning("Error al comprobar plan dietetico duplicado");
            e.printStackTrace();
        }

        return false;
    }

    // Obtiene el plan completo de una consulta concreta
    public List<PlanDietetico> obtenerPorConsulta(int consultaId) {
        List<PlanDietetico> planes = new ArrayList<>();

        String sql = """
                    SELECT pd.id, pd.paciente_id, pd.consulta_id, pd.receta_id, pd.dia_semana,
                           pd.tipo_comida, pd.fecha_registro, c.fecha AS fecha_consulta,
                           r.nombre AS nombre_receta, r.ingredientes AS ingredientes_receta,
                           r.preparacion AS preparacion_receta
                    FROM plan_dietetico pd
                    INNER JOIN recetas r ON r.id = pd.receta_id
                    LEFT JOIN consultas c ON c.id = pd.consulta_id
                    WHERE pd.consulta_id = ?
                    ORDER BY
                """ + ordenPlan();

        try (Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, consultaId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    planes.add(mapear(rs));
                }
            }

        } catch (SQLException e) {
            logger.warning("Error al obtener plan dietetico por consulta");
            e.printStackTrace();
        }

        return planes;
    }

    // Obtiene todos los planes guardados para un paciente
    public List<PlanDietetico> obtenerHistorialPorPaciente(int pacienteId) {
        List<PlanDietetico> planes = new ArrayList<>();

        String sql = """
                    SELECT pd.id, pd.paciente_id, pd.consulta_id, pd.receta_id, pd.dia_semana,
                           pd.tipo_comida, pd.fecha_registro, c.fecha AS fecha_consulta,
                           r.nombre AS nombre_receta, r.ingredientes AS ingredientes_receta,
                           r.preparacion AS preparacion_receta
                    FROM plan_dietetico pd
                    INNER JOIN recetas r ON r.id = pd.receta_id
                    LEFT JOIN consultas c ON c.id = pd.consulta_id
                    WHERE pd.paciente_id = ?
                    ORDER BY pd.consulta_id DESC,
                """ + ordenPlan();

        try (Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, pacienteId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    planes.add(mapear(rs));
                }
            }

        } catch (SQLException e) {
            logger.warning("Error al obtener historial de plan dietetico");
            e.printStackTrace();
        }

        return planes;
    }

    // Obtiene el plan mas reciente de un paciente
    public List<PlanDietetico> obtenerUltimoPorPaciente(int pacienteId) {
        List<PlanDietetico> planes = new ArrayList<>();

        String sql = """
                    SELECT pd.id, pd.paciente_id, pd.consulta_id, pd.receta_id, pd.dia_semana,
                           pd.tipo_comida, pd.fecha_registro, c.fecha AS fecha_consulta,
                           r.nombre AS nombre_receta, r.ingredientes AS ingredientes_receta,
                           r.preparacion AS preparacion_receta
                    FROM plan_dietetico pd
                    INNER JOIN recetas r ON r.id = pd.receta_id
                    LEFT JOIN consultas c ON c.id = pd.consulta_id
                    WHERE pd.paciente_id = ?
                      AND pd.consulta_id = (
                          SELECT MAX(consulta_id)
                          FROM plan_dietetico
                          WHERE paciente_id = ?
                            AND consulta_id IS NOT NULL
                      )
                    ORDER BY
                """ + ordenPlan();

        try (Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, pacienteId);
            ps.setInt(2, pacienteId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    planes.add(mapear(rs));
                }
            }

        } catch (SQLException e) {
            logger.warning("Error al obtener ultimo plan dietetico");
            e.printStackTrace();
        }

        return planes;
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM plan_dietetico WHERE id = ?";

        try (Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            logger.warning("Error al eliminar receta del plan dietetico");
            e.printStackTrace();
        }

        return false;
    }

    // Convierte una fila de la base de datos en un item del plan
    private PlanDietetico mapear(ResultSet rs) throws SQLException {
        PlanDietetico plan = new PlanDietetico();

        plan.setId(rs.getInt("id"));
        plan.setPacienteId(rs.getInt("paciente_id"));
        plan.setConsultaId(rs.getInt("consulta_id"));
        plan.setRecetaId(rs.getInt("receta_id"));
        plan.setDiaSemana(rs.getString("dia_semana"));
        plan.setTipoComida(rs.getString("tipo_comida"));
        plan.setNombreReceta(rs.getString("nombre_receta"));
        plan.setIngredientesReceta(rs.getString("ingredientes_receta"));
        plan.setPreparacionReceta(rs.getString("preparacion_receta"));
        plan.setFechaConsulta(rs.getString("fecha_consulta"));
        plan.setFechaRegistro(rs.getString("fecha_registro"));

        return plan;
    }

    private String ordenPlan() {
        return """
                        CASE pd.dia_semana
                            WHEN 'Lunes' THEN 1
                            WHEN 'Martes' THEN 2
                            WHEN 'Miercoles' THEN 3
                            WHEN 'Jueves' THEN 4
                            WHEN 'Viernes' THEN 5
                            WHEN 'Sabado' THEN 6
                            WHEN 'Domingo' THEN 7
                            ELSE 8
                        END,
                        CASE pd.tipo_comida
                            WHEN 'Desayuno' THEN 1
                            WHEN 'Media mañana' THEN 2
                            WHEN 'Comida' THEN 3
                            WHEN 'Merienda' THEN 4
                            WHEN 'Cena' THEN 5
                            ELSE 6
                        END
                """;
    }
}
