package com.nutriallin.controlador;

import com.nutriallin.dao.UsuarioDAO;
import com.nutriallin.modelo.Usuario;
import com.nutriallin.util.ConfiguracionApp;
import com.nutriallin.util.PasswordHasher;
import com.nutriallin.util.SesionUsuario;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

// Controla el inicio de sesion y los accesos desde el login
public class LoginControlador {

    // Objetos

    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    // Variables

    @FXML
    private Button botonRegistrarse;

    @FXML
    private TextField campoUsuario;

    @FXML
    private PasswordField campoPassword;

    // Métodos

    @FXML
    // Valida usuario y contrasena antes de entrar a la aplicacion
    private void iniciarSesion() {
        String nombre = campoUsuario.getText();
        String password = campoPassword.getText();

        if (nombre.isEmpty() || password.isEmpty()) {
            mostrarErrorLogin();
            return;
        }
        // Primero se busca el usuario en la Base de datos con UsuarioDAO
        Usuario usuario = usuarioDAO.buscarPorNombre(nombre);

        if (usuario == null) {
            mostrarErrorLogin();
            return;
        }
        // Aqui verifico la contraseña con el hash gaurdado
        if (PasswordHasher.verificarPassword(password, usuario.getPasswordHash())) {
            SesionUsuario.iniciarSesion(usuario.getId(), usuario.getNombre(), usuario.getEmail(), password);
            irAPrincipal();
        } else {
            mostrarErrorLogin();
        }
    }

    private void mostrarErrorLogin() {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error");
        alerta.setHeaderText("Error");
        alerta.setContentText("Error, Usuario o Contraseña incorrecta");
        alerta.showAndWait();
    }

   // Abre la pantalla principal
   private void irAPrincipal() {
    try {
        FXMLLoader cargador = new FXMLLoader(getClass().getResource("/vista/principal.fxml"));

        Scene escenaActual = campoPassword.getScene();
        Stage ventana = (Stage) escenaActual.getWindow();

        Scene escena = new Scene(
                cargador.load(),
                escenaActual.getWidth(),
                escenaActual.getHeight()
        );

        PrincipalControlador controlador = cargador.getController();
        controlador.cargarUsuario(campoUsuario.getText());

        ConfiguracionApp.aplicar(escena);
        ventana.setScene(escena);
        ventana.setMaximized(true);

    } catch (Exception e) {
        e.printStackTrace();
    }
}

    @FXML
    // Abre la pantalla para crear una cuenta 
    private void irARegistro(ActionEvent event) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/vista/registro.fxml"));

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

    @FXML
    // Abre la pantalla para recuperar la contraseña
    private void irARecuperarPassword(ActionEvent event) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/vista/recuperar_password.fxml"));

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
   @FXML
private void pulsarEnter(KeyEvent event) {

    if (event.getCode() == KeyCode.ENTER) {
        iniciarSesion();
    }
}
}
