package com.nutriallin.util;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;


public class PasswordHasher {

    private static final int longitud_minima = 6;
    private static final String mensaje_requisitos =
            "La contraseña debe tener al menos 6 caracteres, una mayúscula y un carácter especial";

    // Crea un hash seguro para guardar la contraseña se guarda con el formato salt:hash para poder verificarla
    public static String hashPassword(String password) {

        try {

            byte[] salt = generarSalt();

            MessageDigest md = MessageDigest.getInstance("SHA-256");

            md.update(salt);

            byte[] hash = md.digest(password.getBytes());

            // El salt se guarda en Base64 porque puede contener bytes no imprimibles
            String saltTexto = Base64.getEncoder().encodeToString(salt);
            String hashTexto = bytesAHex(hash);

            return saltTexto + ":" + hashTexto;

        } catch (Exception e) {
            throw new RuntimeException("Error al hashear la contraseña");
        }
    }

    // Comprueba si la contraseña escrita coincide con la guardada para ello reutiliza el salt original y compara el hash resultante
    public static boolean verificarPassword(String password, String passwordGuardada) {

        try {

            String[] partes = passwordGuardada.split(":");

            String saltTexto = partes[0];
            String hashGuardado = partes[1];

            byte[] salt = Base64.getDecoder().decode(saltTexto);

            MessageDigest md = MessageDigest.getInstance("SHA-256");

            md.update(salt);

            byte[] hash = md.digest(password.getBytes());

            String hashNuevo = bytesAHex(hash);

            return hashNuevo.equals(hashGuardado);

        } catch (Exception e) {
            return false;
        }
    }

    // Valida los requisitos minimos antes de registrar o cambiar la contraseña
    public static boolean cumpleRequisitos(String password) {
        if (password == null || password.length() < longitud_minima) {
            return false;
        }

        boolean tieneMayuscula = false;
        boolean tieneCaracterEspecial = false;

        for (int i = 0; i < password.length(); i++) {
            char caracter = password.charAt(i);

            if (Character.isUpperCase(caracter)) {
                tieneMayuscula = true;
            } else if (!Character.isLetterOrDigit(caracter)) {
                tieneCaracterEspecial = true;
            }
        }

        return tieneMayuscula && tieneCaracterEspecial;
    }

    public static String mensajeRequisitos() {
        return mensaje_requisitos;
    }

    // Genera un salt aleatorio para que dos contraseñas iguales no produzcan el mismo hash
    private static byte[] generarSalt() {

        SecureRandom random = new SecureRandom();

        byte[] salt = new byte[16];

        random.nextBytes(salt);

        return salt;
    }

    // Convierte el hash binario a texto hexadecimal para guardarlo en SQLite
    private static String bytesAHex(byte[] bytes) {

        StringBuilder hex = new StringBuilder();

        for (byte b : bytes) {

            String s = Integer.toHexString(0xff & b);

            if (s.length() == 1) {
                hex.append('0');
            }

            hex.append(s);
        }

        return hex.toString();
    }
}
