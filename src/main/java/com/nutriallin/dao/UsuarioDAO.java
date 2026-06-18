package com.nutriallin.dao;

import com.nutriallin.modelo.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Logger;

// Gestiona los usuarios y sus datos de acceso
public class UsuarioDAO {

    private static final Logger logger = Logger.getLogger(UsuarioDAO.class.getName());

    // Registra un usuario nuevo con su contrasena cifrada
    public boolean registrar(Usuario usuario) {
        String sql = """
            INSERT INTO usuarios (nombre, email, password_hash)
            VALUES (?, ?, ?)
        """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, usuario.getNombre());
            sentencia.setString(2, usuario.getEmail());
            sentencia.setString(3, usuario.getPasswordHash());

            sentencia.executeUpdate();
            return true;

        } catch (SQLException e) {
            logger.warning("Error al registrar usuario");
            logger.warning(e.getMessage());
            return false;
        }
    }

    // Busca un usuario por su nombre para iniciar sesion
    public Usuario buscarPorNombre(String nombre) {
        String sql = "SELECT * FROM usuarios WHERE nombre = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, nombre);

            ResultSet resultado = sentencia.executeQuery();

            if (resultado.next()) {
                return crearUsuarioDesdeResultado(resultado);
            }

        } catch (SQLException e) {
            logger.warning("Error al buscar usuario por nombre");
            logger.warning(e.getMessage());
        }

        return null;
    }

    // Busca un usuario por correo para registro y recuperacion
    public Usuario buscarPorEmail(String email) {
        String sql = "SELECT * FROM usuarios WHERE email = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, email);

            ResultSet resultado = sentencia.executeQuery();

            if (resultado.next()) {
                return crearUsuarioDesdeResultado(resultado);
            }

        } catch (SQLException e) {
            logger.warning("Error al buscar usuario por email");
            logger.warning(e.getMessage());
        }

        return null;
    }

    // Cambia la contrasena guardada de un usuario
    public boolean actualizarPassword(String email, String nuevoHash) {
        String sql = "UPDATE usuarios SET password_hash = ? WHERE email = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, nuevoHash);
            sentencia.setString(2, email);

            return sentencia.executeUpdate() > 0;

        } catch (SQLException e) {
            logger.warning("Error al actualizar la contraseña");
            logger.warning(e.getMessage());
            return false;
        }
    }

    public boolean existeEmail(String email) {
        return buscarPorEmail(email) != null;
    }

    // Elimina la cuenta y los datos relacionados del usuario
    public boolean eliminarCuentaConDatos(int usuarioId) {
        try (Connection conexion = ConexionBD.conectar()) {
            conexion.setAutoCommit(false);

            eliminarPorPaciente(conexion, "paciente_alimentos", usuarioId);
            eliminarPorPaciente(conexion, "mediciones", usuarioId);
            eliminarPorPaciente(conexion, "datos_analiticos", usuarioId);
            eliminarPorPaciente(conexion, "consultas", usuarioId);
            eliminarPorPaciente(conexion, "consultas_programadas", usuarioId);
            eliminarDirecto(conexion, "pacientes", "usuario_id", usuarioId);
            eliminarDirecto(conexion, "usuarios", "id", usuarioId);

            conexion.commit();
            return true;

        } catch (SQLException e) {
            logger.warning("Error al eliminar cuenta");
            logger.warning(e.getMessage());
            return false;
        }
    }

    private void eliminarPorPaciente(Connection conexion, String tabla, int usuarioId) throws SQLException {
        String sql = "DELETE FROM " + tabla + " WHERE paciente_id IN (SELECT id FROM pacientes WHERE usuario_id = ?)";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, usuarioId);
            sentencia.executeUpdate();
        }
    }

    private void eliminarDirecto(Connection conexion, String tabla, String columna, int valor) throws SQLException {
        String sql = "DELETE FROM " + tabla + " WHERE " + columna + " = ?";

        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, valor);
            sentencia.executeUpdate();
        }
    }

    // Convierte una fila de usuarios en un objeto Usuario
    private Usuario crearUsuarioDesdeResultado(ResultSet resultado) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setId(resultado.getInt("id"));
        usuario.setNombre(resultado.getString("nombre"));
        usuario.setEmail(resultado.getString("email"));
        usuario.setPasswordHash(resultado.getString("password_hash"));
        return usuario;
    }
}
