package com.nutriallin.dao;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.logging.Logger;

// Crea y actualiza las tablas necesarias de la base de datos
public class InicializadorBD {

    private static final Logger logger = Logger.getLogger(InicializadorBD.class.getName());

    // Prepara la estructura de SQLite al arrancar la aplicacion
    public static void crearTablas() {

        String tablaUsuarios = """
                    CREATE TABLE IF NOT EXISTS usuarios (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        nombre TEXT NOT NULL,
                        email TEXT NOT NULL UNIQUE,
                        password_hash TEXT NOT NULL,
                        fecha_registro TEXT DEFAULT CURRENT_TIMESTAMP
                    );
                """;

        String tablaPacientes = """
                    CREATE TABLE IF NOT EXISTS pacientes (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        usuario_id INTEGER,
                        nombre TEXT NOT NULL,
                        apellidos TEXT,
                        fecha_nacimiento TEXT,
                        dni TEXT,
                        estado_civil TEXT,
                        nacionalidad TEXT,
                        direccion TEXT,
                        codigo_postal TEXT,
                        telefono TEXT,
                        correo TEXT,
                        talla REAL,
                        peso_inicial REAL,
                        imc_inicial REAL,
                        imc_ideal REAL,
                        peso_ideal REAL,
                        masa_magra REAL,
                        masa_grasa REAL,
                        patologias TEXT,
                        medicacion TEXT,
                        antecedentes_familiares TEXT,
                        fumador TEXT,
                        frecuencia_fumador TEXT,
                        alergias_intolerancias TEXT,
                        actividad_fisica TEXT,
                        frecuencia_consumo_alimentos TEXT,
                        fecha_registro TEXT DEFAULT CURRENT_TIMESTAMP,
                        FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
                    );
                """;

        String tablaMediciones = """
                    CREATE TABLE IF NOT EXISTS mediciones (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        paciente_id INTEGER NOT NULL,
                        fecha TEXT,
                        semana INTEGER,
                        peso REAL,
                        imc REAL,
                        masa_magra REAL,
                        masa_grasa REAL,
                        circunferencia_cintura REAL,
                        circunferencia_cadera REAL,
                        circunferencia_muslo REAL,
                        circunferencia_pierna REAL,
                        pliegue_biceps REAL,
                        pliegue_triceps REAL,
                        pliegue_subescapular REAL,
                        pliegue_suprailiaco REAL,
                        kcal_consumir REAL,
                        FOREIGN KEY (paciente_id) REFERENCES pacientes(id)
                    );
                """;

        String tablaDatosAnaliticos = """
                    CREATE TABLE IF NOT EXISTS datos_analiticos (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        paciente_id INTEGER NOT NULL,
                        fecha TEXT,
                        tension_arterial TEXT,
                        FOREIGN KEY (paciente_id) REFERENCES pacientes(id)
                    );
                """;

        String tablaConsultas = """
                    CREATE TABLE IF NOT EXISTS consultas (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        paciente_id INTEGER NOT NULL,
                        fecha TEXT,
                        motivo TEXT,
                        peso REAL,
                        desayuno TEXT,
                        media_manana TEXT,
                        comida TEXT,
                        merienda TEXT,
                        cena TEXT,
                        snacks TEXT,
                        agua TEXT,
                        actividad_fisica TEXT,
                        hambre_ansiedad TEXT,
                        digestion TEXT,
                        sueno TEXT,
                        objetivo TEXT,
                        adherencia TEXT,
                        observaciones TEXT,
                        recomendaciones TEXT,
                        fecha_registro TEXT DEFAULT CURRENT_TIMESTAMP,
                        FOREIGN KEY (paciente_id) REFERENCES pacientes(id)
                    );
                """;

        String tablaConsultasProgramadas = """
                    CREATE TABLE IF NOT EXISTS consultas_programadas (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        paciente_id INTEGER NOT NULL,
                        fecha TEXT NOT NULL,
                        hora TEXT,
                        fecha_registro TEXT DEFAULT CURRENT_TIMESTAMP,
                        FOREIGN KEY (paciente_id) REFERENCES pacientes(id)
                    );
                """;

        String tablaAlimentos = """
                    CREATE TABLE IF NOT EXISTS alimentos (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        tipo TEXT NOT NULL,
                        nombre TEXT NOT NULL,
                        grupo TEXT,
                        cantidad REAL,
                        unidad TEXT,
                        energia REAL,
                        grasa REAL,
                        hidratos_carbono REAL,
                        proteina REAL,
                        fibra REAL,
                        fecha_registro TEXT DEFAULT CURRENT_TIMESTAMP
                    );
                """;

        String tablaPacienteAlimentos = """
                    CREATE TABLE IF NOT EXISTS paciente_alimentos (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        paciente_id INTEGER NOT NULL,
                        alimento_id INTEGER NOT NULL,
                        fecha_registro TEXT DEFAULT CURRENT_TIMESTAMP,
                        FOREIGN KEY (paciente_id) REFERENCES pacientes(id),
                        FOREIGN KEY (alimento_id) REFERENCES alimentos(id)
                    );
                """;

        String tablaRecetas = """
                    CREATE TABLE IF NOT EXISTS recetas (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        nombre TEXT NOT NULL,
                        tipo TEXT,
                        ingredientes TEXT,
                        preparacion TEXT,
                        energia REAL,
                        proteina REAL,
                        grasa REAL,
                        hidratos_carbono REAL,
                        fibra REAL,
                        tiempo_preparacion TEXT,
                        objetivo TEXT,
                        fecha_registro TEXT DEFAULT CURRENT_TIMESTAMP
                    );
                """;

        String tablaPlanDietetico = """
                    CREATE TABLE IF NOT EXISTS plan_dietetico (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        paciente_id INTEGER NOT NULL,
                        consulta_id INTEGER,
                        receta_id INTEGER NOT NULL,
                        dia_semana TEXT,
                        tipo_comida TEXT,
                        fecha_registro TEXT DEFAULT CURRENT_TIMESTAMP,
                        FOREIGN KEY (paciente_id) REFERENCES pacientes(id),
                        FOREIGN KEY (consulta_id) REFERENCES consultas(id),
                        FOREIGN KEY (receta_id) REFERENCES recetas(id)
                    );
                """;

        try (Connection conexion = ConexionBD.conectar();
                Statement sentencia = conexion.createStatement()) {

            sentencia.execute(tablaUsuarios);
            sentencia.execute(tablaPacientes);
            sentencia.execute(tablaMediciones);
            sentencia.execute(tablaDatosAnaliticos);
            sentencia.execute(tablaConsultas);
            sentencia.execute(tablaConsultasProgramadas);
            sentencia.execute(tablaAlimentos);
            sentencia.execute(tablaPacienteAlimentos);
            sentencia.execute(tablaRecetas);
            sentencia.execute(tablaPlanDietetico);
            eliminarPacienteAlimentosDuplicados(sentencia);
            crearIndicePacienteAlimentos(sentencia);
            agregarColumnaSiFalta(sentencia, "pacientes", "patologias", "TEXT");
            agregarColumnaSiFalta(sentencia, "pacientes", "medicacion", "TEXT");
            agregarColumnaSiFalta(sentencia, "pacientes", "antecedentes_familiares", "TEXT");
            agregarColumnaSiFalta(sentencia, "pacientes", "fumador", "TEXT");
            agregarColumnaSiFalta(sentencia, "pacientes", "frecuencia_fumador", "TEXT");
            agregarColumnaSiFalta(sentencia, "pacientes", "alergias_intolerancias", "TEXT");
            agregarColumnaSiFalta(sentencia, "pacientes", "actividad_fisica", "TEXT");
            agregarColumnaSiFalta(sentencia, "pacientes", "frecuencia_consumo_alimentos", "TEXT");
            agregarColumnaSiFalta(sentencia, "consultas_programadas", "hora", "TEXT");
            agregarColumnaSiFalta(sentencia, "alimentos", "fibra", "REAL");
            agregarColumnaSiFalta(sentencia, "plan_dietetico", "consulta_id", "INTEGER");
            agregarColumnaSiFalta(sentencia, "consultas", "recomendaciones", "TEXT");
            crearIndicePlanDietetico(sentencia);

            logger.info("Tablas creadas correctamente");

        } catch (SQLException e) {
            logger.warning("Error al crear las tablas");
            e.printStackTrace();
        }
    }

    // Añade una columna si la base de datos viene de una version antigua
    private static void agregarColumnaSiFalta(Statement sentencia, String tabla, String columna, String tipo) {
        try {
            sentencia.execute("ALTER TABLE " + tabla + " ADD COLUMN " + columna + " " + tipo);
        } catch (SQLException e) {
            if (!e.getMessage().toLowerCase().contains("duplicate column name")) {
                logger.warning("No se pudo agregar la columna " + columna + " en " + tabla);
                e.printStackTrace();
            }
        }
    }

    private static void eliminarPacienteAlimentosDuplicados(Statement sentencia) {
        try {
            sentencia.execute("""
                        DELETE FROM paciente_alimentos
                        WHERE id NOT IN (
                            SELECT MIN(id)
                            FROM paciente_alimentos
                            GROUP BY paciente_id, alimento_id
                        )
                    """);
        } catch (SQLException e) {
            logger.info("No se pudieron eliminar alimentos duplicados de pacientes");
            e.printStackTrace();
        }
    }

    private static void crearIndicePacienteAlimentos(Statement sentencia) {
        try {
            sentencia.execute("""
                        CREATE UNIQUE INDEX IF NOT EXISTS idx_paciente_alimentos_unico
                        ON paciente_alimentos (paciente_id, alimento_id)
                    """);
        } catch (SQLException e) {
            logger.warning("No se pudo crear el indice unico de alimentos por paciente");
            e.printStackTrace();
        }
    }

    private static void crearIndicePlanDietetico(Statement sentencia) {
        try {
            sentencia.execute("""
                        CREATE INDEX IF NOT EXISTS idx_plan_dietetico_consulta
                        ON plan_dietetico (consulta_id, dia_semana, tipo_comida)
                    """);
        } catch (SQLException e) {
            logger.warning("No se pudo crear el indice de plan dietetico por consulta");
            e.printStackTrace();
        }
    }
}
