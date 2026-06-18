package com.nutriallin.controlador;

import com.nutriallin.dao.UsuarioDAO;
import com.nutriallin.util.ConfiguracionApp;
import com.nutriallin.util.PasswordHasher;
import com.nutriallin.util.SincronizacionSupabase;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

// Controla la pantalla para recuperar la contrasena
public class RecuperarPasswordControlador {

    private static final int puertoRecuperacion = 53124;
    private static final String rutaRecuperacion = "/recuperar-password";
    private static final String redirectRecuperacion =
            "http://localhost:" + puertoRecuperacion + rutaRecuperacion;

    @FXML
    private TextField campoEmail;

    @FXML
    private PasswordField campoNuevaPassword;

    @FXML
    private PasswordField campoConfirmarPassword;

    @FXML
    private Label labelMensaje;

    @FXML
    private Label labelInstrucciones;

    @FXML
    private Button botonCambiarPassword;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final SincronizacionSupabase sincronizacionSupabase = new SincronizacionSupabase();

    private ServerSocket servidorRecuperacion;
    private String emailPendiente;
    private String tokenRecuperacion;

    @FXML
    private void initialize() {
        mostrarPasoEmail();
    }

    @FXML
    // Envia el email o guarda la nueva contrasena si ya se ha confirmado el enlace
    private void cambiarPassword() {
        if (tokenRecuperacion == null || tokenRecuperacion.isBlank()) {
            enviarEmailRecuperacion();
        } else {
            guardarNuevaPassword();
        }
    }

    private void enviarEmailRecuperacion() {
        String email = campoEmail.getText().trim();

        if (email.isEmpty()) {
            mostrarMensajeError("Introduce tu correo electrónico");
            return;
        }

        if (!usuarioDAO.existeEmail(email)) {
            mostrarMensajeError("No existe ningún usuario con ese email");
            return;
        }

        try {
            iniciarServidorRecuperacion();
            emailPendiente = email;
            sincronizacionSupabase.solicitarRecuperacionPassword(email, redirectRecuperacion);
            mostrarMensajeCorrecto("Te hemos enviado un email. Abre el enlace para establecer una nueva contraseña.");
        } catch (IOException | InterruptedException e) {
            mostrarMensajeError("No se pudo enviar el email de recuperación.");

            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void guardarNuevaPassword() {
        String nuevaPassword = campoNuevaPassword.getText();
        String confirmarPassword = campoConfirmarPassword.getText();

        if (nuevaPassword.isEmpty() || confirmarPassword.isEmpty()) {
            mostrarMensajeError("Escribe y confirma la nueva contraseña");
            return;
        }

        if (!nuevaPassword.equals(confirmarPassword)) {
            mostrarMensajeError("Las contraseñas no coinciden");
            return;
        }

        if (!PasswordHasher.cumpleRequisitos(nuevaPassword)) {
            mostrarMensajeError(PasswordHasher.mensajeRequisitos());
            return;
        }

        try {
            sincronizacionSupabase.actualizarPasswordConToken(tokenRecuperacion, nuevaPassword);
            String nuevoHash = PasswordHasher.hashPassword(nuevaPassword);
            boolean actualizado = usuarioDAO.actualizarPassword(emailPendiente, nuevoHash);

            if (actualizado) {
                mostrarMensajeCorrecto("Contraseña actualizada correctamente. Ya puedes iniciar sesión.");
                tokenRecuperacion = "";
                detenerServidorRecuperacion();
            } else {
                mostrarMensajeError("La contraseña se cambió en Supabase, pero no se pudo actualizar la copia local.");
            }
        } catch (IOException | InterruptedException e) {
            mostrarMensajeError("No se pudo actualizar la contraseña.");

            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void mostrarPasoEmail() {
        campoNuevaPassword.setVisible(false);
        campoNuevaPassword.setManaged(false);
        campoConfirmarPassword.setVisible(false);
        campoConfirmarPassword.setManaged(false);
        campoEmail.setDisable(false);
        labelInstrucciones.setText("Introduce tu correo para recibir el enlace de recuperación");
        botonCambiarPassword.setText("Enviar email de recuperación");
    }

    private void mostrarPasoNuevaPassword(String token) {
        tokenRecuperacion = token;
        campoNuevaPassword.clear();
        campoConfirmarPassword.clear();
        campoNuevaPassword.setVisible(true);
        campoNuevaPassword.setManaged(true);
        campoConfirmarPassword.setVisible(true);
        campoConfirmarPassword.setManaged(true);
        campoEmail.setDisable(true);
        labelInstrucciones.setText("Enlace confirmado. Escribe tu nueva contraseña");
        botonCambiarPassword.setText("Cambiar contraseña");
        mostrarMensajeCorrecto("Enlace confirmado. Ya puedes establecer una nueva contraseña.");
    }

    private void iniciarServidorRecuperacion() throws IOException {
        if (servidorRecuperacion != null && !servidorRecuperacion.isClosed()) {
            return;
        }

        servidorRecuperacion = new ServerSocket(puertoRecuperacion);
        Thread hilo = new Thread(this::escucharRecuperacion);
        hilo.setDaemon(true);
        hilo.start();
    }

    private void escucharRecuperacion() {
        while (servidorRecuperacion != null && !servidorRecuperacion.isClosed()) {
            try (Socket cliente = servidorRecuperacion.accept()) {
                atenderPeticion(cliente);
            } catch (IOException e) {
                return;
            }
        }
    }

    private void atenderPeticion(Socket cliente) throws IOException {
        BufferedReader entrada = new BufferedReader(new InputStreamReader(cliente.getInputStream(), StandardCharsets.UTF_8));
        PrintWriter salida = new PrintWriter(cliente.getOutputStream(), true, StandardCharsets.UTF_8);

        String primeraLinea = entrada.readLine();
        if (primeraLinea == null) {
            return;
        }

        int longitudContenido = leerCabeceras(entrada);

        if (primeraLinea.startsWith("POST /token")) {
            char[] buffer = new char[longitudContenido];
            int leidos = entrada.read(buffer);
            String cuerpo = "";
            if (leidos > 0) {
                cuerpo = new String(buffer, 0, leidos);
            }

            recibirUrlConfirmacion(cuerpo);
            responderTexto(salida, "Contraseña preparada. Vuelve a NutriAllin.");
        } else {
            responderHtmlConfirmacion(salida);
        }
    }

    private int leerCabeceras(BufferedReader entrada) throws IOException {
        int longitudContenido = 0;
        String linea = entrada.readLine();

        while (linea != null && !linea.isEmpty()) {
            String lineaMinuscula = linea.toLowerCase();
            if (lineaMinuscula.startsWith("content-length:")) {
                String valor = linea.substring("content-length:".length()).trim();
                longitudContenido = Integer.parseInt(valor);
            }

            linea = entrada.readLine();
        }

        return longitudContenido;
    }

    private void responderHtmlConfirmacion(PrintWriter salida) {
        String html = """
                <!doctype html>
                <html lang="es">
                <head><meta charset="utf-8"><title>NutriAllin</title></head>
                <body style="font-family: Arial; padding: 40px;">
                    <h2>Recuperación de contraseña</h2>
                    <p>Confirmando enlace con NutriAllin...</p>
                    <script>
                        fetch('/token', {
                            method: 'POST',
                            headers: {'Content-Type': 'application/x-www-form-urlencoded'},
                            body: 'url=' + encodeURIComponent(window.location.href)
                        }).then(function() {
                            document.body.innerHTML = '<h2>Enlace confirmado</h2><p>Vuelve a NutriAllin para establecer tu nueva contraseña.</p>';
                        });
                    </script>
                </body>
                </html>
                """;

        salida.print("HTTP/1.1 200 OK\r\n");
        salida.print("Content-Type: text/html; charset=UTF-8\r\n");
        salida.print("Content-Length: " + html.getBytes(StandardCharsets.UTF_8).length + "\r\n");
        salida.print("\r\n");
        salida.print(html);
        salida.flush();
    }

    private void responderTexto(PrintWriter salida, String texto) {
        salida.print("HTTP/1.1 200 OK\r\n");
        salida.print("Content-Type: text/plain; charset=UTF-8\r\n");
        salida.print("Content-Length: " + texto.getBytes(StandardCharsets.UTF_8).length + "\r\n");
        salida.print("\r\n");
        salida.print(texto);
        salida.flush();
    }

    private void recibirUrlConfirmacion(String cuerpo) {
        String url = extraerParametroUrl(cuerpo);
        String token = extraerToken(url);

        if (token.isBlank()) {
            Platform.runLater(() -> mostrarMensajeError("El enlace no contiene un token válido."));
            return;
        }

        Platform.runLater(() -> mostrarPasoNuevaPassword(token));
    }

    private String extraerParametroUrl(String cuerpo) {
        String prefijo = "url=";
        if (!cuerpo.startsWith(prefijo)) {
            return "";
        }

        return URLDecoder.decode(cuerpo.substring(prefijo.length()), StandardCharsets.UTF_8);
    }

    private String extraerToken(String url) {
        String token = extraerParametro(url, "access_token");
        if (!token.isBlank()) {
            return token;
        }

        return extraerParametro(url, "token");
    }

    private String extraerParametro(String url, String nombre) {
        String patron = nombre + "=";
        int inicio = url.indexOf(patron);
        if (inicio < 0) {
            return "";
        }

        inicio = inicio + patron.length();
        int fin = url.length();
        int ampersand = url.indexOf("&", inicio);
        if (ampersand >= 0) {
            fin = ampersand;
        }

        return URLDecoder.decode(url.substring(inicio, fin), StandardCharsets.UTF_8);
    }

    private void detenerServidorRecuperacion() {
        if (servidorRecuperacion == null) {
            return;
        }

        try {
            servidorRecuperacion.close();
        } catch (IOException e) {
            // No es necesario mostrar aviso al cerrar el servidor temporal.
        }
    }

    private void mostrarMensajeCorrecto(String mensaje) {
        labelMensaje.setStyle("-fx-text-fill: green;");
        labelMensaje.setText(mensaje);
    }

    private void mostrarMensajeError(String mensaje) {
        labelMensaje.setStyle("-fx-text-fill: red;");
        labelMensaje.setText(mensaje);
    }

    @FXML
    // Vuelve a la pantalla de login
    private void volverLogin(ActionEvent event) {
        detenerServidorRecuperacion();

        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/vista/login.fxml"));
            Stage ventana = (Stage) ((Node) event.getSource()).getScene().getWindow();

            Scene escena = new Scene(
                    cargador.load(),
                    ventana.getScene().getWidth(),
                    ventana.getScene().getHeight());

            ConfiguracionApp.aplicar(escena);
            ventana.setScene(escena);
            ventana.setMaximized(true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
