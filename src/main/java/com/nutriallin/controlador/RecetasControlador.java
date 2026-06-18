package com.nutriallin.controlador;

import com.nutriallin.dao.RecetaDAO;
import com.nutriallin.modelo.Receta;
import com.nutriallin.util.ConfiguracionApp;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

// Controla la biblioteca general de recetas
public class RecetasControlador implements Initializable {

    @FXML
    private TableView<Receta> tablaRecetas;
    @FXML
    private TableColumn<Receta, String> colNombre;
    @FXML
    private TableColumn<Receta, String> colTipo;
    @FXML
    private TableColumn<Receta, Double> colEnergia;
    @FXML
    private TableColumn<Receta, Double> colProteina;
    @FXML
    private TableColumn<Receta, String> colTiempo;
    @FXML
    private TableColumn<Receta, String> colObjetivo;
    @FXML
    private Label labelEstado;
    @FXML
    private TextField txtBuscarReceta;

    private final RecetaDAO recetaDAO = new RecetaDAO();
    private ObservableList<Receta> listaRecetas;

    @Override
    // Prepara la tabla y carga las recetas guardadas
    public void initialize(URL url, ResourceBundle rb) {
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colEnergia.setCellValueFactory(new PropertyValueFactory<>("energia"));
        colProteina.setCellValueFactory(new PropertyValueFactory<>("proteina"));
        colTiempo.setCellValueFactory(new PropertyValueFactory<>("tiempoPreparacion"));
        colObjetivo.setCellValueFactory(new PropertyValueFactory<>("objetivo"));

        txtBuscarReceta.textProperty().addListener((observable, valorAnterior, valorNuevo) -> filtrarRecetas());
        cargarRecetas();
    }

    @FXML
    // Abre el formulario para crear una receta
    private void agregarReceta() {
        mostrarFormulario(null);
    }

    @FXML
    // Abre el formulario con los datos de la receta seleccionada
    private void editarReceta() {
        Receta receta = tablaRecetas.getSelectionModel().getSelectedItem();

        if (receta == null) {
            mostrarAviso("Selecciona una receta", "Elige una receta de la tabla antes de editar.");
            return;
        }

        mostrarFormulario(receta);
    }

    @FXML
    // Elimina la receta seleccionada de la biblioteca
    private void eliminarReceta() {
        Receta receta = tablaRecetas.getSelectionModel().getSelectedItem();

        if (receta == null) {
            mostrarAviso("Selecciona una receta", "Elige una receta de la tabla antes de eliminar.");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Eliminar receta");
        alerta.setHeaderText("¿Eliminar esta receta?");
        alerta.setContentText(receta.getNombre());

        if (alerta.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK
                && recetaDAO.eliminar(receta.getId())) {
            cargarRecetas();
        }
    }

    // Recarga la tabla de recetas desde la base de datos
    private void cargarRecetas() {
        listaRecetas = FXCollections.observableArrayList(recetaDAO.obtenerTodas());
        filtrarRecetas();
        actualizarEstado(listaRecetas.size());
    }

    @FXML
    // Filtra la tabla usando el texto del buscador
    private void filtrarRecetas() {
        if (listaRecetas == null) {
            return;
        }

        String texto = txtBuscarReceta.getText().toLowerCase().trim();

        if (texto.isEmpty()) {
            tablaRecetas.setItems(listaRecetas);
            actualizarEstado(listaRecetas.size());
            return;
        }

        ObservableList<Receta> recetasFiltradas = FXCollections.observableArrayList();

        for (Receta receta : listaRecetas) {
            String nombre = receta.getNombre();

            if (nombre != null && nombre.toLowerCase().contains(texto)) {
                recetasFiltradas.add(receta);
            }
        }

        tablaRecetas.setItems(recetasFiltradas);
        actualizarEstado(recetasFiltradas.size());
    }

    private void actualizarEstado(int cantidad) {
        String plural = "s";
        if (cantidad == 1) {
            plural = "";
        }

        labelEstado.setText(cantidad + " receta" + plural);
    }

    // Muestra el formulario para crear o editar una receta
    private void mostrarFormulario(Receta recetaEditar) {
        TextField txtNombre = new TextField();
        TextField txtTipo = new TextField();
        TextArea txtIngredientes = new TextArea();
        TextArea txtPreparacion = new TextArea();
        TextField txtEnergia = new TextField();
        TextField txtProteina = new TextField();
        TextField txtGrasa = new TextField();
        TextField txtHidratos = new TextField();
        TextField txtFibra = new TextField();
        TextField txtTiempo = new TextField();
        TextField txtObjetivo = new TextField();

        txtIngredientes.setPrefRowCount(3);
        txtPreparacion.setPrefRowCount(3);

        if (recetaEditar != null) {
            txtNombre.setText(texto(recetaEditar.getNombre()));
            txtTipo.setText(texto(recetaEditar.getTipo()));
            txtIngredientes.setText(texto(recetaEditar.getIngredientes()));
            txtPreparacion.setText(texto(recetaEditar.getPreparacion()));
            txtEnergia.setText(numeroTexto(recetaEditar.getEnergia()));
            txtProteina.setText(numeroTexto(recetaEditar.getProteina()));
            txtGrasa.setText(numeroTexto(recetaEditar.getGrasa()));
            txtHidratos.setText(numeroTexto(recetaEditar.getHidratosCarbono()));
            txtFibra.setText(numeroTexto(recetaEditar.getFibra()));
            txtTiempo.setText(texto(recetaEditar.getTiempoPreparacion()));
            txtObjetivo.setText(texto(recetaEditar.getObjetivo()));
        }

        GridPane formulario = new GridPane();
        formulario.setHgap(12);
        formulario.setVgap(10);
        formulario.setStyle("-fx-padding: 10;");

        formulario.add(new Label("Nombre"), 0, 0);
        formulario.add(txtNombre, 0, 1);
        formulario.add(new Label("Tipo"), 1, 0);
        formulario.add(txtTipo, 1, 1);
        formulario.add(new Label("Ingredientes"), 0, 2);
        formulario.add(txtIngredientes, 0, 3);
        formulario.add(new Label("Preparación"), 1, 2);
        formulario.add(txtPreparacion, 1, 3);
        formulario.add(new Label("Kcal"), 0, 4);
        formulario.add(txtEnergia, 0, 5);
        formulario.add(new Label("Proteína"), 1, 4);
        formulario.add(txtProteina, 1, 5);
        formulario.add(new Label("Grasa"), 0, 6);
        formulario.add(txtGrasa, 0, 7);
        formulario.add(new Label("Hidratos carbono"), 1, 6);
        formulario.add(txtHidratos, 1, 7);
        formulario.add(new Label("Fibra"), 0, 8);
        formulario.add(txtFibra, 0, 9);
        formulario.add(new Label("Tiempo preparación"), 1, 8);
        formulario.add(txtTiempo, 1, 9);
        formulario.add(new Label("Objetivo"), 0, 10);
        formulario.add(txtObjetivo, 0, 11, 2, 1);

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Receta");
        dialogo.getDialogPane().setContent(formulario);
        dialogo.getDialogPane().getButtonTypes().addAll(
                new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE),
                ButtonType.CANCEL);

        dialogo.showAndWait().ifPresent(respuesta -> {
            if (respuesta.getButtonData() == ButtonBar.ButtonData.OK_DONE) {
                guardarDesdeFormulario(recetaEditar, txtNombre, txtTipo, txtIngredientes, txtPreparacion,
                        txtEnergia, txtProteina, txtGrasa, txtHidratos, txtFibra, txtTiempo, txtObjetivo);
            }
        });
    }

    // Guarda una receta creada o modificada desde el formulario
    private void guardarDesdeFormulario(
            Receta recetaEditar,
            TextField txtNombre,
            TextField txtTipo,
            TextArea txtIngredientes,
            TextArea txtPreparacion,
            TextField txtEnergia,
            TextField txtProteina,
            TextField txtGrasa,
            TextField txtHidratos,
            TextField txtFibra,
            TextField txtTiempo,
            TextField txtObjetivo) {

        if (txtNombre.getText().isBlank()) {
            mostrarAviso("Falta el nombre", "Escribe el nombre de la receta antes de guardar.");
            return;
        }

        Receta receta;
        if (recetaEditar == null) {
            receta = new Receta();
        } else {
            receta = recetaEditar;
        }

        receta.setNombre(txtNombre.getText().trim());
        receta.setTipo(txtTipo.getText().trim());
        receta.setIngredientes(txtIngredientes.getText().trim());
        receta.setPreparacion(txtPreparacion.getText().trim());
        receta.setEnergia(numero(txtEnergia.getText()));
        receta.setProteina(numero(txtProteina.getText()));
        receta.setGrasa(numero(txtGrasa.getText()));
        receta.setHidratosCarbono(numero(txtHidratos.getText()));
        receta.setFibra(numero(txtFibra.getText()));
        receta.setTiempoPreparacion(txtTiempo.getText().trim());
        receta.setObjetivo(txtObjetivo.getText().trim());

        boolean correcto;
        if (recetaEditar == null) {
            correcto = recetaDAO.guardar(receta);
        } else {
            correcto = recetaDAO.actualizar(receta);
        }

        if (correcto) {
            cargarRecetas();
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
    private void irConfiguracion() {
        cambiarEscena("/vista/configuracion.fxml");
    }

    @FXML
    private void cerrarSesion() {
        cambiarEscena("/vista/login.fxml");
    }

    private double numero(String texto) {
        if (texto == null || texto.isBlank()) {
            return 0;
        }

        try {
            return Double.parseDouble(texto.trim().replace(",", "."));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String numeroTexto(double valor) {
        if (valor == 0) {
            return "";
        }

        return String.valueOf(valor);
    }

    private String texto(String valor) {
        if (valor == null) {
            return "";
        }

        return valor;
    }

    private void mostrarAviso(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    // Cambia a otra pantalla de la aplicacion
    private void cambiarEscena(String rutaFxml) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(rutaFxml));
            Stage ventana = (Stage) tablaRecetas.getScene().getWindow();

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
