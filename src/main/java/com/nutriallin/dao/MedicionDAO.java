package com.nutriallin.dao;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.nutriallin.modelo.Medicion;
import java.util.logging.Logger;

// Guarda y consulta las mediciones del paciente
public class MedicionDAO {

    private static final Logger logger = Logger.getLogger(MedicionDAO.class.getName());

    // Guarda una medicion nueva para el historial
    public boolean guardar(Medicion medicion) {
        String sql = """
            INSERT INTO mediciones (
                paciente_id, fecha, semana, peso, imc,
                masa_magra, masa_grasa,
                circunferencia_cintura, circunferencia_cadera,
                circunferencia_muslo, circunferencia_pierna,
                pliegue_biceps, pliegue_triceps,
                pliegue_subescapular, pliegue_suprailiaco,
                kcal_consumir
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, medicion.getPacienteId());
            ps.setString(2, medicion.getFecha());
            ps.setInt(3, medicion.getSemana());
            ps.setDouble(4, medicion.getPeso());
            ps.setDouble(5, medicion.getImc());
            ps.setDouble(6, medicion.getMasaMagra());
            ps.setDouble(7, medicion.getMasaGrasa());
            ps.setDouble(8, medicion.getCircunferenciaCintura());
            ps.setDouble(9, medicion.getCircunferenciaCadera());
            ps.setDouble(10, medicion.getCircunferenciaMuslo());
            ps.setDouble(11, medicion.getCircunferenciaPierna());
            ps.setDouble(12, medicion.getPliegueBiceps());
            ps.setDouble(13, medicion.getPliegueTriceps());
            ps.setDouble(14, medicion.getPliegueSubescapular());
            ps.setDouble(15, medicion.getPliegueSuprailiaco());
            ps.setDouble(16, medicion.getKcalConsumir());

            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            logger.warning("Error al guardar medición");
            e.printStackTrace();
            return false;
        }
    }

    // Guarda o sustituye la medicion inicial del paciente
    public boolean guardarOActualizarInicial(Medicion medicion) {
        Integer idMedicion = obtenerIdMedicionInicial(medicion.getPacienteId());

        if (idMedicion == null) {
            return guardar(medicion);
        }

        String sql = """
            UPDATE mediciones SET
                fecha = ?,
                semana = ?,
                peso = ?,
                imc = ?,
                masa_magra = ?,
                masa_grasa = ?,
                circunferencia_cintura = ?,
                circunferencia_cadera = ?,
                circunferencia_muslo = ?,
                circunferencia_pierna = ?,
                pliegue_biceps = ?,
                pliegue_triceps = ?,
                pliegue_subescapular = ?,
                pliegue_suprailiaco = ?,
                kcal_consumir = ?
            WHERE id = ?
        """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, medicion.getFecha());
            ps.setInt(2, medicion.getSemana());
            ps.setDouble(3, medicion.getPeso());
            ps.setDouble(4, medicion.getImc());
            ps.setDouble(5, medicion.getMasaMagra());
            ps.setDouble(6, medicion.getMasaGrasa());
            ps.setDouble(7, medicion.getCircunferenciaCintura());
            ps.setDouble(8, medicion.getCircunferenciaCadera());
            ps.setDouble(9, medicion.getCircunferenciaMuslo());
            ps.setDouble(10, medicion.getCircunferenciaPierna());
            ps.setDouble(11, medicion.getPliegueBiceps());
            ps.setDouble(12, medicion.getPliegueTriceps());
            ps.setDouble(13, medicion.getPliegueSubescapular());
            ps.setDouble(14, medicion.getPliegueSuprailiaco());
            ps.setDouble(15, medicion.getKcalConsumir());
            ps.setInt(16, idMedicion);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            logger.warning("Error al actualizar medición inicial");
            e.printStackTrace();
            return false;
        }
    }

    private Integer obtenerIdMedicionInicial(int pacienteId) {
        String sql = """
            SELECT id
            FROM mediciones
            WHERE paciente_id = ? AND semana = 0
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
            logger.warning("Error al buscar medición inicial");
            e.printStackTrace();
        }

        return null;
    }

    // Obtiene las mediciones de un paciente ordenadas por fecha
    public List<Medicion> obtenerPorPaciente(int pacienteId) {
        List<Medicion> mediciones = new ArrayList<>();

        String sql = """
            SELECT *
            FROM mediciones
            WHERE paciente_id = ?
            ORDER BY fecha DESC, semana DESC, id DESC
        """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, pacienteId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Medicion medicion = new Medicion();

                    medicion.setId(rs.getInt("id"));
                    medicion.setPacienteId(rs.getInt("paciente_id"));
                    medicion.setFecha(rs.getString("fecha"));
                    medicion.setSemana(rs.getInt("semana"));
                    medicion.setPeso(rs.getDouble("peso"));
                    medicion.setImc(rs.getDouble("imc"));
                    medicion.setMasaMagra(rs.getDouble("masa_magra"));
                    medicion.setMasaGrasa(rs.getDouble("masa_grasa"));
                    medicion.setCircunferenciaCintura(rs.getDouble("circunferencia_cintura"));
                    medicion.setCircunferenciaCadera(rs.getDouble("circunferencia_cadera"));
                    medicion.setCircunferenciaMuslo(rs.getDouble("circunferencia_muslo"));
                    medicion.setCircunferenciaPierna(rs.getDouble("circunferencia_pierna"));
                    medicion.setPliegueBiceps(rs.getDouble("pliegue_biceps"));
                    medicion.setPliegueTriceps(rs.getDouble("pliegue_triceps"));
                    medicion.setPliegueSubescapular(rs.getDouble("pliegue_subescapular"));
                    medicion.setPliegueSuprailiaco(rs.getDouble("pliegue_suprailiaco"));
                    medicion.setKcalConsumir(rs.getDouble("kcal_consumir"));

                    mediciones.add(medicion);
                }
            }

        } catch (SQLException e) {
            logger.warning("Error al obtener mediciones");
            e.printStackTrace();
        }

        return mediciones;
    }
}
