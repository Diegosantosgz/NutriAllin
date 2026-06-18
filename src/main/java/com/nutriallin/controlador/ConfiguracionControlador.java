package com.nutriallin.controlador;

import com.nutriallin.dao.ConexionBD;
import com.nutriallin.dao.InicializadorBD;
import com.nutriallin.dao.UsuarioDAO;
import com.nutriallin.util.ConfiguracionApp;
import com.nutriallin.util.PasswordHasher;
import com.nutriallin.util.SesionUsuario;
import com.nutriallin.util.SincronizacionAutomaticaSupabase;
import com.nutriallin.util.SincronizacionSupabase;

import net.lingala.zip4j.ZipFile;
import net.lingala.zip4j.model.ZipParameters;
import net.lingala.zip4j.model.enums.AesKeyStrength;
import net.lingala.zip4j.model.enums.CompressionLevel;
import net.lingala.zip4j.model.enums.CompressionMethod;
import net.lingala.zip4j.model.enums.EncryptionMethod;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.Optional;
import java.util.ResourceBundle;


public class ConfiguracionControlador implements Initializable {

    private static final String nombreBdZip = "nutriallin.db";

    @FXML
    private ComboBox<String> comboTema;
    @FXML
    private ComboBox<String> comboFuente;
    @FXML
    private Label labelEstado;
    @FXML
    private Label labelEstadoNube;
    @FXML
    private CheckBox checkSincronizacionAutomaticaSupabase;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final SincronizacionSupabase sincronizacionSupabase = new SincronizacionSupabase();

    @Override
    // aqui carga las preferencias guardadas al abrir configuracion
    public void initialize(URL url, ResourceBundle rb) {
        comboTema.setItems(FXCollections.observableArrayList("Claro", "Oscuro"));
        comboFuente.setItems(FXCollections.observableArrayList("Est\u00e1ndar", "Grande", "Gigante"));

        comboTema.setValue(ConfiguracionApp.getTema());
        comboFuente.setValue(ConfiguracionApp.getFuente());
        checkSincronizacionAutomaticaSupabase.setSelected(SincronizacionAutomaticaSupabase.estaActivada());
    }

    @FXML
    // Guarda el tema y la fuente 
    private void guardarConfiguracion() {
        ConfiguracionApp.setTema(comboTema.getValue());
        ConfiguracionApp.setFuente(comboFuente.getValue());

        ConfiguracionApp.aplicar(labelEstado.getScene());
        labelEstado.setText("Configuraci\u00f3n guardada correctamente");
    }

    @FXML
    private void guardarSincronizacionAutomaticaSupabase() {
        SincronizacionAutomaticaSupabase.establecerActivada(checkSincronizacionAutomaticaSupabase.isSelected());

        if (checkSincronizacionAutomaticaSupabase.isSelected()) {
            labelEstadoNube.setText("Sincronización automática activada cada 15 minutos");
        } else {
            labelEstadoNube.setText("Sincronización automática desactivada");
        }
    }

    @FXML
    // Sube la base de datos local como copia en la nube
    private void subirCopiaSupabase() {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Sincronizar copia");
        confirmacion.setHeaderText("\u00bfSincronizar los datos con la nube?");
        confirmacion.setContentText("Se actualizar\u00e1 la copia guardada en Supabase con los datos actuales.");

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            if (!asegurarSesionSupabase()) {
                return;
            }

            sincronizacionSupabase.subirCopiaActual();
            mostrarAviso("Copia subida", "La copia en Supabase se ha actualizado correctamente.");
            labelEstadoNube.setText("Copia subida a Supabase");
        } catch (IOException | InterruptedException e) {
            mostrarAviso("Error al subir", e.getMessage());
            labelEstadoNube.setText("No se pudo subir la copia");

            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
        }
    }

    @FXML
    // Restaura la copia guardada en Supabase sustituyendo la base local
    private void restaurarCopiaSupabase() {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Restaurar copia");
        confirmacion.setHeaderText("\u00bfRestaurar la copia de Supabase?");
        confirmacion.setContentText("Se sustituir\u00e1n los datos actuales por los datos guardados en la nube.");

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            if (!asegurarSesionSupabase()) {
                return;
            }

            String emailSesion = SesionUsuario.getEmailUsuario();
            String passwordSesion = SesionUsuario.getPasswordTemporal();

            byte[] datos = sincronizacionSupabase.descargarCopia();
            Files.write(Path.of(ConexionBD.getRutaArchivo()), datos);
            InicializadorBD.crearTablas();
            mantenerPasswordActual(emailSesion, passwordSesion);
            SesionUsuario.cerrarSesion();
            mostrarAviso("Copia restaurada", "Los datos se han restaurado desde Supabase. Inicia sesi\u00f3n de nuevo para cargar la copia.");
            cambiarEscena("/vista/login.fxml");
        } catch (IOException | InterruptedException e) {
            mostrarAviso("Error al restaurar", e.getMessage());
            labelEstadoNube.setText("No se pudo restaurar la copia");

            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
        }
    }

    // Usa el correo y la contrasena escritos en el login local
    private boolean asegurarSesionSupabase() throws IOException, InterruptedException {
        if (sincronizacionSupabase.haySesionIniciada()) {
            return true;
        }

        if (!SesionUsuario.tieneCredencialesSupabase()) {
            throw new IOException("Inicia sesion de nuevo para sincronizar con la nube");
        }

        sincronizacionSupabase.iniciarSesionOCrearCuenta(SesionUsuario.getEmailUsuario(), SesionUsuario.getPasswordTemporal());

        return true;
    }

    private void mantenerPasswordActual(String email, String password) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            return;
        }

        String hashActual = PasswordHasher.hashPassword(password);
        usuarioDAO.actualizarPassword(email, hashActual);
    }


     // Copia la base de datos a un zip cifrado
    @FXML
   
    private void exportarDatos() {
        FileChooser selectorArchivo = new FileChooser();
        selectorArchivo.setTitle("Guardar copia de seguridad");
        selectorArchivo.setInitialFileName("nutriallin-copia-" + LocalDate.now() + ".zip");
        selectorArchivo.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Copia protegida ZIP", "*.zip"));

        Stage ventana = (Stage) labelEstado.getScene().getWindow();
        File destino = selectorArchivo.showSaveDialog(ventana);

        if (destino == null) {
            return;
        }

        Optional<String> password = pedirPasswordCopia("Proteger copia", "Escribe la contraseña para proteger el archivo ZIP.");
        if (password.isEmpty()) {
            return;
        }

        try {
            exportarZipCifrado(destino, password.get());
            mostrarAviso("Copia exportada", "Los datos se han guardado en un ZIP protegido con contraseña.");
            labelEstado.setText("Datos exportados correctamente");
        } catch (IOException | RuntimeException e) {
            mostrarAviso("Error al exportar", "No se pudo guardar la copia de seguridad.");
            e.printStackTrace();
        }
    }



    @FXML
    // Sustituye la base de datos actual por una copia zip cifrada
    private void importarDatos() {
        FileChooser selectorArchivo = new FileChooser();
        selectorArchivo.setTitle("Seleccionar copia de seguridad");
        selectorArchivo.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Copia protegida ZIP", "*.zip"));

        Stage ventana = (Stage) labelEstado.getScene().getWindow();
        File origen = selectorArchivo.showOpenDialog(ventana);

        if (origen == null) {
            return;
        }

        Optional<String> password = pedirPasswordCopia("Abrir copia", "Escribe la contraseña del archivo ZIP.");
        if (password.isEmpty()) {
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Importar datos");
        confirmacion.setHeaderText("¿Importar esta copia?");
        confirmacion.setContentText("Se sustituirán los datos actuales por los de la copia seleccionada.");

        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            importarZipCifrado(origen, password.get());
            InicializadorBD.crearTablas();
            mostrarAviso("Datos importados", "La copia se ha importado correctamente.");
            labelEstado.setText("Datos importados correctamente");
        } catch (IOException | RuntimeException e) {
            mostrarAviso("Error al importar", "No se pudo importar la copia seleccionada. Revisa la contraseña.");
            e.printStackTrace();
        }
    }

    private void exportarZipCifrado(File destino, String password) throws IOException {
        Files.deleteIfExists(destino.toPath());

        ZipParameters parametros = new ZipParameters();
        parametros.setCompressionMethod(CompressionMethod.DEFLATE);
        parametros.setCompressionLevel(CompressionLevel.NORMAL);
        parametros.setEncryptFiles(true);
        parametros.setEncryptionMethod(EncryptionMethod.AES);
        parametros.setAesKeyStrength(AesKeyStrength.KEY_STRENGTH_256);
        parametros.setFileNameInZip(nombreBdZip);

        try (ZipFile zip = new ZipFile(destino, password.toCharArray())) {
            zip.addFile(Path.of(ConexionBD.getRutaArchivo()).toFile(), parametros);
        }
    }

    private void importarZipCifrado(File origen, String password) throws IOException {
        Path carpetaTemporal = Files.createTempDirectory("nutriallin-import-");

        try (ZipFile zip = new ZipFile(origen, password.toCharArray())) {
            zip.extractFile(nombreBdZip, carpetaTemporal.toString());

            Path baseExtraida = carpetaTemporal.resolve(nombreBdZip);
            if (!Files.exists(baseExtraida)) {
                throw new IOException("La copia no contiene la base de datos.");
            }

            Files.copy(baseExtraida, Path.of(ConexionBD.getRutaArchivo()), StandardCopyOption.REPLACE_EXISTING);
        } finally {
            borrarTemporal(carpetaTemporal);
        }
    }

    private Optional<String> pedirPasswordCopia(String titulo, String mensaje) {
        PasswordField campoPassword = new PasswordField();
        campoPassword.setPromptText("Contraseña");
        campoPassword.setMaxWidth(320);

        Dialog<String> dialogo = new Dialog<>();
        dialogo.setTitle(titulo);
        dialogo.setHeaderText(mensaje);
        dialogo.getDialogPane().setContent(campoPassword);
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialogo.setResultConverter(boton -> {
            if (boton == ButtonType.OK) {
                return campoPassword.getText();
            }

            return null;
        });

        Optional<String> resultado = dialogo.showAndWait();
        if (resultado.isEmpty() || resultado.get().isBlank()) {
            return Optional.empty();
        }

        return resultado;
    }

    private void borrarTemporal(Path carpetaTemporal) {
        try {
            if (!Files.exists(carpetaTemporal)) {
                return;
            }

            Files.walk(carpetaTemporal)
                    .sorted((primero, segundo) -> segundo.compareTo(primero))
                    .forEach(ruta -> {
                        try {
                            Files.deleteIfExists(ruta);
                        } catch (IOException e) {
                            // Si no se puede borrar un temporal, no afecta a la importacion.
                        }
                    });
        } catch (IOException e) {
            // Si no se puede recorrer el temporal, no afecta a la importacion.
        }
    }

    @FXML
    // Este método borra la cuenta con la que estas iniciado sesion
    private void eliminarCuenta() {
        ButtonType botonSi = new ButtonType("Sí");
        ButtonType botonNo = new ButtonType("No");

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar cuenta");
        confirmacion.setHeaderText("¿Seguro que quiere eliminar su cuenta?");
        confirmacion.setContentText("Perderá todos sus datos no guardados.");
        confirmacion.getButtonTypes().setAll(botonSi, botonNo);

        ButtonType respuesta = confirmacion.showAndWait().orElse(botonNo);

        if (respuesta != botonSi) {
            return;
        }

        if (usuarioDAO.eliminarCuentaConDatos(SesionUsuario.getUsuarioId())) {
            SesionUsuario.cerrarSesion();
            mostrarAviso("Cuenta eliminada", "La cuenta y sus datos se han eliminado.");
            cambiarEscena("/vista/login.fxml");
        } else {
            mostrarAviso("Error al eliminar", "No se pudo eliminar la cuenta.");
        }
    }

    @FXML
    private void irInicio() {
        cambiarEscena("/vista/principal.fxml");
    }

    @FXML
    private void irPacientes() {
        cambiarEscena("/vista/pacientes.fxml");
    }

    @FXML
    private void irAgenda() {
        cambiarEscena("/vista/agenda.fxml");
    }

    @FXML
    private void irAlimentos() {
        cambiarEscena("/vista/alimentos.fxml");
    }

    @FXML
    private void irRecetas() {
        cambiarEscena("/vista/recetas.fxml");
    }

    @FXML
    private void cerrarSesion() {
        SesionUsuario.cerrarSesion();
        cambiarEscena("/vista/login.fxml");
    }

    private void mostrarAviso(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    // Cambia a otra pantalla aplicando la configuracion visual
    private void cambiarEscena(String rutaFxml) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(rutaFxml));
            Stage ventana = (Stage) labelEstado.getScene().getWindow();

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
