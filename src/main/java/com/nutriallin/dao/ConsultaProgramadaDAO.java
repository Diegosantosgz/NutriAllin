package com.nutriallin.dao;

import com.nutriallin.modelo.ConsultaProgramada;
import com.nutriallin.util.SesionUsuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

// Gestiona las citas de la agenda
public class ConsultaProgramadaDAO {

    private static final Logger logger = Logger.getLogger(ConsultaProgramadaDAO.class.getName());

    // Guarda una cita programada para un paciente
    public boolean guardar(ConsultaProgramada consulta) {
        String sql = """
                    INSERT INTO consultas_programadas (paciente_id, fecha, hora)
                    VALUES (?, ?, ?)
                """;

        try (Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, consulta.getPacienteId());
            ps.setString(2, consulta.getFecha());
            ps.setString(3, consulta.getHora());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            logger.warning("Error al guardar consulta programada");
            e.printStackTrace();
        }

        return false;
    }

    // Obtiene las citas dentro de un rango de fechas
    public List<ConsultaProgramada> obtenerEntreFechas(String fechaInicio, String fechaFin) {
        List<ConsultaProgramada> consultas = new ArrayList<>();

        String sql = """
                    SELECT cp.id, cp.paciente_id, cp.fecha, cp.hora, p.nombre, p.apellidos
                    FROM consultas_programadas cp
                    INNER JOIN pacientes p ON p.id = cp.paciente_id
                    WHERE cp.fecha BETWEEN ? AND ?
                    AND p.usuario_id = ?
                    ORDER BY cp.fecha ASC, cp.hora ASC, p.nombre ASC
                """;

        try (Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, fechaInicio);
            ps.setString(2, fechaFin);
            ps.setInt(3, SesionUsuario.getUsuarioId());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    consultas.add(mapear(rs));
                }
            }

        } catch (SQLException e) {
            logger.warning("Error al obtener consultas programadas");
            e.printStackTrace();
        }

        return consultas;
    }

    // Busca la siguiente cita a partir de una fecha
    public ConsultaProgramada obtenerProxima(String fechaDesde) {
        String sql = """
                    SELECT cp.id, cp.paciente_id, cp.fecha, cp.hora, p.nombre, p.apellidos
                    FROM consultas_programadas cp
                    INNER JOIN pacientes p ON p.id = cp.paciente_id
                    WHERE cp.fecha >= ?
                    AND p.usuario_id = ?
                    ORDER BY cp.fecha ASC, cp.hora ASC, p.nombre ASC
                    LIMIT 1
                """;

        try (Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, fechaDesde);
            ps.setInt(2, SesionUsuario.getUsuarioId());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }

        } catch (SQLException e) {
            logger.warning("Error al obtener la proxima consulta programada");
            e.printStackTrace();
        }

        return null;
    }

    // Carga las proximas citas para el panel principal
    public List<ConsultaProgramada> obtenerProximas(String fechaDesde, int limite) {
        List<ConsultaProgramada> consultas = new ArrayList<>();

        String sql = """
                    SELECT cp.id, cp.paciente_id, cp.fecha, cp.hora, p.nombre, p.apellidos
                    FROM consultas_programadas cp
                    INNER JOIN pacientes p ON p.id = cp.paciente_id
                    WHERE cp.fecha >= ?
                    AND p.usuario_id = ?
                    ORDER BY cp.fecha ASC, cp.hora ASC, p.nombre ASC
                    LIMIT ?
                """;

        try (Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, fechaDesde);
            ps.setInt(2, SesionUsuario.getUsuarioId());
            ps.setInt(3, limite);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    consultas.add(mapear(rs));
                }
            }

        } catch (SQLException e) {
            logger.warning("Error al obtener proximas consultas programadas");
            e.printStackTrace();
        }

        return consultas;
    }

    public boolean eliminar(int idConsulta) {
        String sql = "DELETE FROM consultas_programadas WHERE id = ?";

        try (Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idConsulta);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            logger.warning("Error al eliminar consulta programada");
            e.printStackTrace();
        }

        return false;
    }

    // Convierte una fila de agenda en una consulta programada
    private ConsultaProgramada mapear(ResultSet rs) throws SQLException {
        ConsultaProgramada consulta = new ConsultaProgramada();
        String nombre = rs.getString("nombre");
        String apellidos = rs.getString("apellidos");

        consulta.setId(rs.getInt("id"));
        consulta.setPacienteId(rs.getInt("paciente_id"));
        consulta.setFecha(rs.getString("fecha"));
        consulta.setHora(rs.getString("hora"));

        String nombreSeguro;
        if (nombre == null) {
            nombreSeguro = "";
        } else {
            nombreSeguro = nombre;
        }

        String apellidosSeguros;
        if (apellidos == null) {
            apellidosSeguros = "";
        } else {
            apellidosSeguros = apellidos;
        }

        consulta.setNombrePaciente((nombreSeguro + " " + apellidosSeguros).trim());

        return consulta;
    }
}
