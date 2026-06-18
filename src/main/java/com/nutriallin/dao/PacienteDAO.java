package com.nutriallin.dao;

import com.nutriallin.modelo.Paciente;
import com.nutriallin.util.SesionUsuario;
import java.util.logging.Logger;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Gestiona los pacientes guardados para cada usuario
public class PacienteDAO {

    private static final Logger logger = Logger.getLogger(PacienteDAO.class.getName());

    // Este metodo sirve para guardar un paciente en la base de datos
    public int guardar(Paciente paciente) {

        String sql = """
                    INSERT INTO pacientes (
                        usuario_id, nombre, apellidos, fecha_nacimiento, dni,
                        estado_civil, nacionalidad, direccion, codigo_postal,
                        telefono, correo, talla, peso_inicial, imc_inicial,
                        imc_ideal, peso_ideal, masa_magra, masa_grasa,
                        patologias, medicacion, antecedentes_familiares,
                        fumador, frecuencia_fumador, alergias_intolerancias,
                        actividad_fisica, frecuencia_consumo_alimentos
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, paciente.getUsuarioId());
            ps.setString(2, paciente.getNombre());
            ps.setString(3, paciente.getApellidos());
            ps.setString(4, paciente.getFechaNacimiento());
            ps.setString(5, paciente.getDni());
            ps.setString(6, paciente.getEstadoCivil());
            ps.setString(7, paciente.getNacionalidad());
            ps.setString(8, paciente.getDireccion());
            ps.setString(9, paciente.getCodigoPostal());
            ps.setString(10, paciente.getTelefono());
            ps.setString(11, paciente.getCorreo());
            ps.setDouble(12, paciente.getTalla());
            ps.setDouble(13, paciente.getPesoInicial());
            ps.setDouble(14, paciente.getImcInicial());
            ps.setDouble(15, paciente.getImcIdeal());
            ps.setDouble(16, paciente.getPesoIdeal());
            ps.setDouble(17, paciente.getMasaMagra());
            ps.setDouble(18, paciente.getMasaGrasa());
            ps.setString(19, paciente.getPatologias());
            ps.setString(20, paciente.getMedicacion());
            ps.setString(21, paciente.getAntecedentesFamiliares());
            ps.setString(22, paciente.getFumador());
            ps.setString(23, paciente.getFrecuenciaFumador());
            ps.setString(24, paciente.getAlergiasIntolerancias());
            ps.setString(25, paciente.getActividadFisica());
            ps.setString(26, paciente.getFrecuenciaConsumoAlimentos());

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {

            logger.warning("Error al guardar paciente");
            logger.warning(e.getMessage());
            e.printStackTrace();
        }
        return -1;
    }

    // Este método parece lo mismo que el de arriba pero sirve para el botoón editar
    public boolean actualizar(Paciente paciente) {

    String sql = """
        UPDATE pacientes SET
            nombre = ?,
            apellidos = ?,
            fecha_nacimiento = ?,
            dni = ?,
            estado_civil = ?,
            nacionalidad = ?,
            direccion = ?,
            codigo_postal = ?,
            telefono = ?,
            correo = ?,
            talla = ?,
            peso_inicial = ?,
            imc_inicial = ?,
            imc_ideal = ?,
            peso_ideal = ?,
            masa_magra = ?,
            masa_grasa = ?,
            patologias = ?,
            medicacion = ?,
            antecedentes_familiares = ?,
            fumador = ?,
            frecuencia_fumador = ?,
            alergias_intolerancias = ?,
            actividad_fisica = ?,
            frecuencia_consumo_alimentos = ?
        WHERE id = ?
        AND usuario_id = ?
    """;

    try (Connection conexion = ConexionBD.conectar();
         PreparedStatement ps = conexion.prepareStatement(sql)) {

        ps.setString(1, paciente.getNombre());
        ps.setString(2, paciente.getApellidos());
        ps.setString(3, paciente.getFechaNacimiento());
        ps.setString(4, paciente.getDni());
        ps.setString(5, paciente.getEstadoCivil());
        ps.setString(6, paciente.getNacionalidad());
        ps.setString(7, paciente.getDireccion());
        ps.setString(8, paciente.getCodigoPostal());
        ps.setString(9, paciente.getTelefono());
        ps.setString(10, paciente.getCorreo());
        ps.setDouble(11, paciente.getTalla());
        ps.setDouble(12, paciente.getPesoInicial());
        ps.setDouble(13, paciente.getImcInicial());
        ps.setDouble(14, paciente.getImcIdeal());
        ps.setDouble(15, paciente.getPesoIdeal());
        ps.setDouble(16, paciente.getMasaMagra());
        ps.setDouble(17, paciente.getMasaGrasa());
        ps.setString(18, paciente.getPatologias());
        ps.setString(19, paciente.getMedicacion());
        ps.setString(20, paciente.getAntecedentesFamiliares());
        ps.setString(21, paciente.getFumador());
        ps.setString(22, paciente.getFrecuenciaFumador());
        ps.setString(23, paciente.getAlergiasIntolerancias());
        ps.setString(24, paciente.getActividadFisica());
        ps.setString(25, paciente.getFrecuenciaConsumoAlimentos());
        ps.setInt(26, paciente.getId());
        ps.setInt(27, SesionUsuario.getUsuarioId());

        return ps.executeUpdate() > 0;

    } catch (SQLException e) {
        logger.warning("Error al actualizar paciente");
        e.printStackTrace();
    }

    return false;
}

    // Este metodo obtiene todos los pacientes de la base de datos
    public List<Paciente> obtenerTodos() {

        List<Paciente> pacientes = new ArrayList<>();

        String sql = """
                    SELECT p.*,
                           (
                               SELECT c.fecha
                               FROM consultas c
                               WHERE c.paciente_id = p.id
                               ORDER BY c.id DESC
                               LIMIT 1
                           ) AS ultima_consulta
                    FROM pacientes p
                    WHERE p.usuario_id = ?
                    ORDER BY p.nombre
                """;

        try (Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, SesionUsuario.getUsuarioId());

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Paciente paciente = new Paciente();

                    paciente.setId(rs.getInt("id"));
                    paciente.setUsuarioId(rs.getInt("usuario_id"));
                    paciente.setNombre(rs.getString("nombre"));
                    paciente.setApellidos(rs.getString("apellidos"));
                    paciente.setFechaNacimiento(rs.getString("fecha_nacimiento"));
                    paciente.setDni(rs.getString("dni"));
                    paciente.setEstadoCivil(rs.getString("estado_civil"));
                    paciente.setNacionalidad(rs.getString("nacionalidad"));
                    paciente.setDireccion(rs.getString("direccion"));
                    paciente.setCodigoPostal(rs.getString("codigo_postal"));
                    paciente.setTelefono(rs.getString("telefono"));
                    paciente.setCorreo(rs.getString("correo"));
                    paciente.setTalla(rs.getDouble("talla"));
                    paciente.setPesoInicial(rs.getDouble("peso_inicial"));
                    paciente.setImcInicial(rs.getDouble("imc_inicial"));
                    paciente.setImcIdeal(rs.getDouble("imc_ideal"));
                    paciente.setPesoIdeal(rs.getDouble("peso_ideal"));
                    paciente.setMasaMagra(rs.getDouble("masa_magra"));
                    paciente.setMasaGrasa(rs.getDouble("masa_grasa"));
                    paciente.setPatologias(rs.getString("patologias"));
                    paciente.setMedicacion(rs.getString("medicacion"));
                    paciente.setAntecedentesFamiliares(rs.getString("antecedentes_familiares"));
                    paciente.setFumador(rs.getString("fumador"));
                    paciente.setFrecuenciaFumador(rs.getString("frecuencia_fumador"));
                    paciente.setAlergiasIntolerancias(rs.getString("alergias_intolerancias"));
                    paciente.setActividadFisica(rs.getString("actividad_fisica"));
                    paciente.setFrecuenciaConsumoAlimentos(rs.getString("frecuencia_consumo_alimentos"));
                    paciente.setUltimaConsulta(rs.getString("ultima_consulta"));

                    pacientes.add(paciente);
                }
            }

        } catch (SQLException e) {
            logger.warning("Error al obtener pacientes");
            e.printStackTrace();
        }

        return pacientes;
    }

    // Cuenta los pacientes creados desde una fecha concreta
    public int contarNuevosDesde(String fechaDesde) {
        String sql = """
                    SELECT COUNT(*) AS total
                    FROM pacientes
                    WHERE fecha_registro >= ?
                    AND usuario_id = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
                PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, fechaDesde);
            ps.setInt(2, SesionUsuario.getUsuarioId());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }

        } catch (SQLException e) {
            logger.warning("Error al contar pacientes nuevos");
            e.printStackTrace();
        }

        return 0;
    }

    // Este metodo elimina un paciente de la base de datos
    public boolean eliminar(int idPaciente) {

        String sql = "DELETE FROM pacientes WHERE id = ? AND usuario_id = ?";

        try (Connection conexion = ConexionBD.conectar();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setInt(1, idPaciente);
            sentencia.setInt(2, SesionUsuario.getUsuarioId());

            return sentencia.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
}
