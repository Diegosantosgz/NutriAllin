package com.nutriallin.controlador;

import com.nutriallin.dao.UsuarioDAO;
import com.nutriallin.modelo.Usuario;
import com.nutriallin.util.ConfiguracionApp;
import com.nutriallin.util.PasswordHasher;
import com.nutriallin.util.SincronizacionSupabase;
import java.util.logging.Logger;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class RegistroControlador {

    private static final Logger logger = Logger.getLogger(RegistroControlador.class.getName());

    

    @FXML
    private TextField campoNombre;

    @FXML
    private TextField campoEmail;

    @FXML
    private PasswordField campoPassword;

    @FXML
    private PasswordField campoConfirmarPassword;

    @FXML
    private Label labelMensaje;

    private UsuarioDAO usuarioDAO = new UsuarioDAO();
    private SincronizacionSupabase sincronizacionSupabase = new SincronizacionSupabase();

    @FXML
    // Valida los datos y registra la cuenta del usuario
    private void registrarUsuario() {

        String nombre = campoNombre.getText();
        String email = campoEmail.getText();
        String password = campoPassword.getText();
        String confirmar = campoConfirmarPassword.getText();

        // Validaciones básicas
        if (nombre.isEmpty() || email.isEmpty() || password.isEmpty()) {
            labelMensaje.setText("Todos los campos son obligatorios");
            return;
        }

        if (!password.equals(confirmar)) {
            labelMensaje.setText("Las contraseñas no coinciden");
            return;
        }

        if (!PasswordHasher.cumpleRequisitos(password)) {
            labelMensaje.setText(PasswordHasher.mensajeRequisitos());
            return;
        }

        if (usuarioDAO.existeEmail(email)) {
            labelMensaje.setText("El email ya está registrado");
            return;
        }

        // Hash de la contraseña
        String hash = PasswordHasher.hashPassword(password);

        Usuario usuario = new Usuario(nombre, email, hash);

        boolean registrado = usuarioDAO.registrar(usuario);

        if (registrado) {
            registrarCuentaSupabase(email, password);
            labelMensaje.setText("Usuario registrado correctamente");
        } else {
            labelMensaje.setText("Error al registrar usuario");
        }
    }

    // Intenta preparar la cuenta remota sin impedir el registro local
    private void registrarCuentaSupabase(String email, String password) {
        try {
            sincronizacionSupabase.registrarCuenta(email, password);
        } catch (Exception e) {
            logger.warning("No se pudo registrar la cuenta en Supabase");
            logger.warning(e.getMessage());
        }
    }

    @FXML

    // Vuelve a la pantalla de login
    private void volverLogin(ActionEvent event) {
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
