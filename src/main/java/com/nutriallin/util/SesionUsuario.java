package com.nutriallin.util;

// Mantiene los datos basicos del usuario que ha iniciado sesion
public class SesionUsuario {

    private static int usuarioId = 1;
    private static String nombreUsuario = "";
    private static String emailUsuario = "";
    private static String passwordTemporal = "";

    private SesionUsuario() {
    }

    // Guarda el usuario  para filtrar sus datos
    public static void iniciarSesion(int id, String nombre, String email, String password) {
        usuarioId = id;
        nombreUsuario = nombre;
        emailUsuario = textoSeguro(email);
        // aqui se mantiene la contraseña en sesion activa
        passwordTemporal = textoSeguro(password);
    }

    public static void iniciarSesion(int id, String nombre) {
        iniciarSesion(id, nombre, "", "");
    }

    // Limpia la sesion cuando el usuario sale de la aplicacion
    public static void cerrarSesion() {
        usuarioId = 1;
        nombreUsuario = "";
        emailUsuario = "";
        passwordTemporal = "";
    }

    public static int getUsuarioId() {
        return usuarioId;
    }

    public static String getNombreUsuario() {
        return nombreUsuario;
    }

    public static String getEmailUsuario() {
        return emailUsuario;
    }

    public static String getPasswordTemporal() {
        return passwordTemporal;
    }

    public static boolean tieneCredencialesSupabase() {
        return !emailUsuario.isBlank() && !passwordTemporal.isBlank();
    }

    private static String textoSeguro(String texto) {
        if (texto == null) {
            return "";
        }

        return texto;
    }
}
