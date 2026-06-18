package com.nutriallin.dao;

import com.nutriallin.modelo.Consulta;
import com.nutriallin.util.SesionUsuario;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

// Gestiona las consultas nutricionales en la base de datos
public class ConsultaDAO {

    private static final Logger logger = Logger.getLogger(ConsultaDAO.class.getName());

    // Guarda una consulta cuando no se necesita recuperar su id
    public boolean guardar(Consulta consulta) {
        return guardarYObtenerId(consulta) > 0;
    }

    // Guarda una consulta y devuelve el id creado por SQLite
    public int guardarYObtenerId(Consulta consulta) {
        String sql = """
            INSERT INTO consultas (
                paciente_id, fecha, motivo, peso,
                desayuno, media_manana, comida, merienda, cena, snacks,
                agua, actividad_fisica, hambre_ansiedad, digestion, sueno,
                objetivo, adherencia, observaciones, recomendaciones
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, consulta.getPacienteId());
            ps.setString(2, consulta.getFecha());
            ps.setString(3, consulta.getMotivo());
            ps.setDouble(4, consulta.getPeso());
            ps.setString(5, consulta.getDesayuno());
            ps.setString(6, consulta.getMediaManana());
            ps.setString(7, consulta.getComida());
            ps.setString(8, consulta.getMerienda());
            ps.setString(9, consulta.getCena());
            ps.setString(10, consulta.getSnacks());
            ps.setString(11, consulta.getAgua());
            ps.setString(12, consulta.getActividadFisica());
            ps.setString(13, consulta.getHambreAnsiedad());
            ps.setString(14, consulta.getDigestion());
            ps.setString(15, consulta.getSueno());
            ps.setString(16, consulta.getObjetivo());
            ps.setString(17, consulta.getAdherencia());
            ps.setString(18, consulta.getObservaciones());
            ps.setString(19, consulta.getRecomendaciones());

            int filas = ps.executeUpdate();

            if (filas == 0) {
                return 0;
            }

            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    return claves.getInt(1);
                }
            }

        } catch (SQLException e) {
            logger.warning("Error al guardar consulta");
            e.printStackTrace();
        }

        return 0;
    }

    // Obtiene el historial de consultas de un paciente
    public List<Consulta> obtenerPorPaciente(int pacienteId) {
        List<Consulta> consultas = new ArrayList<>();

        String sql = """
            SELECT *
            FROM consultas
            WHERE paciente_id = ?
            ORDER BY id DESC
        """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, pacienteId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    consultas.add(mapearConsulta(rs));
                }
            }

        } catch (SQLException e) {
            logger.warning("Error al obtener consultas");
            e.printStackTrace();
        }

        return consultas;
    }

    // Cuenta las consultas registradas para el usuario 
    public int contarTodas() {
        String sql = """
                    SELECT COUNT(*) AS total
                    FROM consultas c
                    INNER JOIN pacientes p ON p.id = c.paciente_id
                    WHERE p.usuario_id = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, SesionUsuario.getUsuarioId());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }

        } catch (SQLException e) {
            logger.warning("Error al contar consultas");
            e.printStackTrace();
        }

        return 0;
    }

    // Convierte una fila de la base de datos en una consulta
    private Consulta mapearConsulta(ResultSet rs) throws SQLException {
        Consulta consulta = new Consulta();

        consulta.setId(rs.getInt("id"));
        consulta.setPacienteId(rs.getInt("paciente_id"));
        consulta.setFecha(rs.getString("fecha"));
        consulta.setMotivo(rs.getString("motivo"));
        consulta.setPeso(rs.getDouble("peso"));
        consulta.setDesayuno(rs.getString("desayuno"));
        consulta.setMediaManana(rs.getString("media_manana"));
        consulta.setComida(rs.getString("comida"));
        consulta.setMerienda(rs.getString("merienda"));
        consulta.setCena(rs.getString("cena"));
        consulta.setSnacks(rs.getString("snacks"));
        consulta.setAgua(rs.getString("agua"));
        consulta.setActividadFisica(rs.getString("actividad_fisica"));
        consulta.setHambreAnsiedad(rs.getString("hambre_ansiedad"));
        consulta.setDigestion(rs.getString("digestion"));
        consulta.setSueno(rs.getString("sueno"));
        consulta.setObjetivo(rs.getString("objetivo"));
        consulta.setAdherencia(rs.getString("adherencia"));
        consulta.setObservaciones(rs.getString("observaciones"));
        consulta.setRecomendaciones(rs.getString("recomendaciones"));

        return consulta;
    }
}
