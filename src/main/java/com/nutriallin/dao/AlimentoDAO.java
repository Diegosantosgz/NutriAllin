package com.nutriallin.dao;

import com.nutriallin.modelo.Alimento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

// Gestiona alimentos y suplementos guardados
public class AlimentoDAO {

    private static final Logger logger = Logger.getLogger(AlimentoDAO.class.getName());

    // Guarda un alimento o suplemento nuevo
    public boolean guardar(Alimento alimento) {
        String sql = """
                    INSERT INTO alimentos (
                        tipo, nombre, grupo, cantidad, unidad,
                        energia, grasa, hidratos_carbono, proteina, fibra
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, alimento.getTipo());
            ps.setString(2, alimento.getNombre());
            ps.setString(3, alimento.getGrupo());
            ps.setDouble(4, alimento.getCantidad());
            ps.setString(5, alimento.getUnidad());
            ps.setDouble(6, alimento.getEnergia());
            ps.setDouble(7, alimento.getGrasa());
            ps.setDouble(8, alimento.getHidratosCarbono());
            ps.setDouble(9, alimento.getProteina());
            ps.setDouble(10, alimento.getFibra());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            logger.warning("Error al guardar alimento");
            e.printStackTrace();
        }

        return false;
    }

    // Carga alimentos o  los suplementos segun el tipo elegido
    public List<Alimento> obtenerPorTipo(String tipo) {
        List<Alimento> alimentos = new ArrayList<>();

        String sql = """
                    SELECT *
                    FROM alimentos
                    WHERE tipo = ?
                    ORDER BY nombre ASC
                """;

        try (Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, tipo);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    alimentos.add(mapear(rs));
                }
            }

        } catch (SQLException e) {
            logger.warning("Error al obtener alimentos");
            e.printStackTrace();
        }

        return alimentos;
    }

    // Elimina un alimento o un suplemento
    public boolean eliminar(int idAlimento) {
        String sql = "DELETE FROM alimentos WHERE id = ?";

        try (Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idAlimento);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            logger.warning("Error al eliminar alimento");
            e.printStackTrace();
        }

        return false;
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
