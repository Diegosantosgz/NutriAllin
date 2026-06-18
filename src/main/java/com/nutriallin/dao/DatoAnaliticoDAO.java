package com.nutriallin.dao;

import com.nutriallin.modelo.DatoAnalitico;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Logger;

// Guarda y consulta los datos analiticos de los pacientes
public class DatoAnaliticoDAO {

    private static final Logger logger = Logger.getLogger(DatoAnaliticoDAO.class.getName());

    // Guarda una analitica nueva del paciente
    public boolean guardar(DatoAnalitico dato) {
        String sql = """
            INSERT INTO datos_analiticos (
                paciente_id, fecha, tension_arterial
            ) VALUES (?, ?, ?)
        """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, dato.getPacienteId());
            ps.setString(2, dato.getFecha());
            ps.setString(3, dato.getTensionArterial());

            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            logger.warning("Error al guardar datos analíticos");
            e.printStackTrace();
            return false;
        }
    }

    // Guarda o actualiza la analitica inicial del paciente
    public boolean guardarOActualizarInicial(DatoAnalitico dato) {
        Integer idDato = obtenerIdDatoInicial(dato.getPacienteId());

        if (idDato == null) {
            return guardar(dato);
        }

        String sql = """
            UPDATE datos_analiticos SET
                fecha = ?,
                tension_arterial = ?
            WHERE id = ?
        """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, dato.getFecha());
            ps.setString(2, dato.getTensionArterial());
            ps.setInt(3, idDato);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            logger.warning("Error al actualizar datos analíticos");
            e.printStackTrace();
            return false;
        }
    }

    // Obtiene la analitica mas reciente de un paciente
    public DatoAnalitico obtenerUltimoPorPaciente(int pacienteId) {
        String sql = """
            SELECT *
            FROM datos_analiticos
            WHERE paciente_id = ?
            ORDER BY fecha DESC, id DESC
            LIMIT 1
        """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, pacienteId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    DatoAnalitico dato = new DatoAnalitico();
                    dato.setId(rs.getInt("id"));
                    dato.setPacienteId(rs.getInt("paciente_id"));
                    dato.setFecha(rs.getString("fecha"));
                    dato.setTensionArterial(rs.getString("tension_arterial"));
                    return dato;
                }
            }

        } catch (SQLException e) {
            logger.warning("Error al obtener datos analíticos");
            e.printStackTrace();
        }

        return null;
    }

    private Integer obtenerIdDatoInicial(int pacienteId) {
        String sql = """
            SELECT id
            FROM datos_analiticos
            WHERE paciente_id = ?
            ORDER BY id ASC
            LIMIT 1
        """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, pacienteId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }

        } catch (SQLException e) {
            logger.warning("Error al buscar datos analíticos iniciales");
            e.printStackTrace();
        }

        return null;
    }
}
