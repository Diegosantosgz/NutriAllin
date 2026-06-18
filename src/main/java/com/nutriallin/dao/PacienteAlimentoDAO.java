package com.nutriallin.dao;

import com.nutriallin.modelo.Alimento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

// Relaciona alimentos y suplementos con pacientes
public class PacienteAlimentoDAO {

    private static final Logger logger = Logger.getLogger(PacienteAlimentoDAO.class.getName());

    // Asigna un alimento a un paciente
    public boolean asignar(int pacienteId, int alimentoId) {
        if (existeAsignacion(pacienteId, alimentoId)) {
            return false;
        }

        String sql = """
                    INSERT INTO paciente_alimentos (paciente_id, alimento_id)
                    VALUES (?, ?)
                """;

        try (Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, pacienteId);
            ps.setInt(2, alimentoId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            logger.warning("Error al asignar alimento al paciente");
            e.printStackTrace();
        }

        return false;
    }

    // Comprueba si el alimento ya esta asignado al paciente
    public boolean existeAsignacion(int pacienteId, int alimentoId) {
        String sql = """
                    SELECT COUNT(*) AS total
                    FROM paciente_alimentos
                    WHERE paciente_id = ?
                    AND alimento_id = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, pacienteId);
            ps.setInt(2, alimentoId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total") > 0;
                }
            }

        } catch (SQLException e) {
            logger.warning("Error al comprobar alimento asignado");
            e.printStackTrace();
        }

        return false;
    }

    // Obtiene los alimentos asignados a un paciente
    public List<Alimento> obtenerPorPaciente(int pacienteId) {
        List<Alimento> alimentos = new ArrayList<>();

        String sql = """
                    SELECT a.*
                    FROM paciente_alimentos pa
                    INNER JOIN alimentos a ON a.id = pa.alimento_id
                    WHERE pa.paciente_id = ?
                    ORDER BY pa.fecha_registro DESC
                """;

        try (Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, pacienteId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    alimentos.add(mapear(rs));
                }
            }

        } catch (SQLException e) {
            logger.warning("Error al obtener alimentos del paciente");
            e.printStackTrace();
        }

        return alimentos;
    }

    // Convierte una fila de la base de datos en un alimento
    private Alimento mapear(ResultSet rs) throws SQLException {
        Alimento alimento = new Alimento();

        alimento.setId(rs.getInt("id"));
        alimento.setTipo(rs.getString("tipo"));
        alimento.setNombre(rs.getString("nombre"));
        alimento.setGrupo(rs.getString("grupo"));
        alimento.setCantidad(rs.getDouble("cantidad"));
        alimento.setUnidad(rs.getString("unidad"));
        alimento.setEnergia(rs.getDouble("energia"));
        alimento.setGrasa(rs.getDouble("grasa"));
        alimento.setHidratosCarbono(rs.getDouble("hidratos_carbono"));
        alimento.setProteina(rs.getDouble("proteina"));
        alimento.setFibra(rs.getDouble("fibra"));

        return alimento;
    }
}
