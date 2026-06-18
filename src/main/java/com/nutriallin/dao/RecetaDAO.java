package com.nutriallin.dao;

import com.nutriallin.modelo.Receta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

// Gestiona la biblioteca general de recetas
public class RecetaDAO {

    private static final Logger logger = Logger.getLogger(RecetaDAO.class.getName());

    // Guarda una receta nueva en la biblioteca
    public boolean guardar(Receta receta) {
        String sql = """
                    INSERT INTO recetas (
                        nombre, tipo, ingredientes, preparacion,
                        energia, proteina, grasa, hidratos_carbono, fibra,
                        tiempo_preparacion, objetivo
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            prepararDatos(ps, receta);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            logger.warning("Error al guardar receta");
            e.printStackTrace();
        }

        return false;
    }

    // Carga todas las recetas ordenadas por nombre
    public List<Receta> obtenerTodas() {
        List<Receta> recetas = new ArrayList<>();

        String sql = """
                    SELECT *
                    FROM recetas
                    ORDER BY nombre ASC
                """;

        try (Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                recetas.add(mapear(rs));
            }

        } catch (SQLException e) {
            logger.warning("Error al obtener recetas");
            e.printStackTrace();
        }

        return recetas;
    }

    // Actualiza una receta existente
    public boolean actualizar(Receta receta) {
        String sql = """
                    UPDATE recetas SET
                        nombre = ?,
                        tipo = ?,
                        ingredientes = ?,
                        preparacion = ?,
                        energia = ?,
                        proteina = ?,
                        grasa = ?,
                        hidratos_carbono = ?,
                        fibra = ?,
                        tiempo_preparacion = ?,
                        objetivo = ?
                    WHERE id = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            prepararDatos(ps, receta);
            ps.setInt(12, receta.getId());
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            logger.warning("Error al actualizar receta");
            e.printStackTrace();
        }

        return false;
    }

    // Elimina una receta de la biblioteca
    public boolean eliminar(int id) {
        String sql = "DELETE FROM recetas WHERE id = ?";

        try (Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            logger.warning("Error al eliminar receta");
            e.printStackTrace();
        }

        return false;
    }

    private void prepararDatos(PreparedStatement ps, Receta receta) throws SQLException {
        ps.setString(1, receta.getNombre());
        ps.setString(2, receta.getTipo());
        ps.setString(3, receta.getIngredientes());
        ps.setString(4, receta.getPreparacion());
        ps.setDouble(5, receta.getEnergia());
        ps.setDouble(6, receta.getProteina());
        ps.setDouble(7, receta.getGrasa());
        ps.setDouble(8, receta.getHidratosCarbono());
        ps.setDouble(9, receta.getFibra());
        ps.setString(10, receta.getTiempoPreparacion());
        ps.setString(11, receta.getObjetivo());
    }

    // Convierte una fila de la base de datos en una receta
    private Receta mapear(ResultSet rs) throws SQLException {
        Receta receta = new Receta();

        receta.setId(rs.getInt("id"));
        receta.setNombre(rs.getString("nombre"));
        receta.setTipo(rs.getString("tipo"));
        receta.setIngredientes(rs.getString("ingredientes"));
        receta.setPreparacion(rs.getString("preparacion"));
        receta.setEnergia(rs.getDouble("energia"));
        receta.setProteina(rs.getDouble("proteina"));
        receta.setGrasa(rs.getDouble("grasa"));
        receta.setHidratosCarbono(rs.getDouble("hidratos_carbono"));
        receta.setFibra(rs.getDouble("fibra"));
        receta.setTiempoPreparacion(rs.getString("tiempo_preparacion"));
        receta.setObjetivo(rs.getString("objetivo"));
        receta.setFechaRegistro(rs.getString("fecha_registro"));

        return receta;
    }
}
