package com.nutriallin.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL = "jdbc:sqlite:src/main/resources/data/nutriallin.db";
    private static final String ruta_archivo = "src/main/resources/data/nutriallin.db";

    // Abre una conexion nueva con la base de datos local
    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static String getRutaArchivo() {
        return ruta_archivo;
    }
}
