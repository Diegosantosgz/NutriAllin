package com.nutriallin.controlador;

import com.nutriallin.dao.AlimentoDAO;
import com.nutriallin.dao.PacienteAlimentoDAO;
import com.nutriallin.dao.PacienteDAO;
import com.nutriallin.modelo.Alimento;
import com.nutriallin.modelo.Paciente;
import com.nutriallin.util.ConfiguracionApp;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

// Controla la pantalla de alimentos y suplementos
public class AlimentosControlador implements Initializable {

    @FXML
    private Button btnAlimentos;
    @FXML
    private Button btnSuplementos;
    @FXML
    private Button btnAgregar;
    @FXML
    private Button btnEliminar;
    @FXML
    private TableView<Alimento> tablaAlimentos;
    @FXML
    private TableColumn<Alimento, String> colNombre;
    @FXML
    private TableColumn<Alimento, Double> colEnergia;
    @FXML
    private TableColumn<Alimento, Double> colGrasa;
    @FXML
    private TableColumn<Alimento, Double> colHidratos;
    @FXML
    private TableColumn<Alimento, Double> colProteina;
    @FXML
    private TableColumn<Alimento, Double> colFibra;
    @FXML
    private Label labelEstado;
    @FXML
    private TextField txtBuscarAlimento;

    private static final String TIPO_ALIMENTO = "Alimento";
    private static final String TIPO_SUPLEMENTO = "Suplemento";
    private static final String ESTILO_TAB_ACTIVA = "-fx-background-color: transparent; -fx-text-fill: #0b63ce; -fx-font-weight: bold; -fx-border-color: #0b63ce; -fx-border-width: 0 0 2 0;";
    private static final String ESTILO_TAB_INACTIVA = "-fx-background-color: transparent; -fx-text-fill: #667085;";

    private String tipoActual = TIPO_ALIMENTO;

    private final AlimentoDAO alimentoDAO = new AlimentoDAO();
    private final PacienteDAO pacienteDAO = new PacienteDAO();
    private final PacienteAlimentoDAO pacienteAlimentoDAO = new PacienteAlimentoDAO();
    private ObservableList<Alimento> listaAlimentos;

    @Override
    // Aqui preparamos la tabla, el buscador y los botones de la pantalla
    public void initialize(URL url, ResourceBundle rb) {
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colEnergia.setCellValueFactory(new PropertyValueFactory<>("energia"));
        colGrasa.setCellValueFactory(new PropertyValueFactory<>("grasa"));
        colHidratos.setCellValueFactory(new PropertyValueFactory<>("hidratosCarbono"));
        colProteina.setCellValueFactory(new PropertyValueFactory<>("proteina"));
        colFibra.setCellValueFactory(new PropertyValueFactory<>("fibra"));

        txtBuscarAlimento.textProperty().addListener((observable, valorAnterior, valorNuevo) -> {
            filtrarAlimentos();
        });

        cargarAlimentos();
        marcarTabActiva();
    }

    @FXML
    private void mostrarAlimentos() {
        tipoActual = TIPO_ALIMENTO;
        cargarAlimentos();
        marcarTabActiva();
    }

    @FXML
    private void mostrarSuplementos() {
        tipoActual = TIPO_SUPLEMENTO;
        cargarAlimentos();
        marcarTabActiva();
    }

    @FXML
    // Abrimos el formulario para crear un alimento o un suplemento
    private void agregarElemento() {
        TextField txtNombre = new TextField();
        TextField txtCantidad = new TextField("100");
        ComboBox<String> comboUnidad = new ComboBox<>(FXCollections.observableArrayList("g", "ml", "unidad"));
        TextField txtEnergia = new TextField();
        TextField txtGrasa = new TextField();
        TextField txtHidratos = new TextField();
        TextField txtProteina = new TextField();
        TextField txtFibra = new TextField();

        comboUnidad.setValue("g");

        GridPane formulario = new GridPane();
        formulario.setHgap(12);
        formulario.setVgap(10);
        formulario.setStyle("-fx-padding: 10;");

        formulario.add(new Label("Nombre"), 0, 0);
        formulario.add(txtNombre, 0, 1);
        formulario.add(new Label("Cantidad"), 1, 0);
        formulario.add(new VBox(6, txtCantidad, comboUnidad), 1, 1);
        formulario.add(new Label("Energía (kcal)"), 0, 2);
        formulario.add(txtEnergia, 0, 3);
        formulario.add(new Label("Grasa (g)"), 1, 2);
        formulario.add(txtGrasa, 1, 3);
        formulario.add(new Label("H. carbono (g)"), 0, 4);
        formulario.add(txtHidratos, 0, 5);
        formulario.add(new Label("Proteína (g)"), 1, 4);
        formulario.add(txtProteina, 1, 5);
        formulario.add(new Label("Fibra (g)"), 0, 6);
        formulario.add(txtFibra, 0, 7);

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Agregar " + tipoActual.toLowerCase());
        dialogo.getDialogPane().setContent(formulario);
        dialogo.getDialogPane().getButtonTypes().addAll(
                new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE),
                ButtonType.CANCEL);

        dialogo.showAndWait().ifPresent(respuesta -> {
            if (respuesta.getButtonData() == ButtonBar.ButtonData.OK_DONE) {
                guardarDesdeFormulario(txtNombre, txtCantidad, comboUnidad,
                        txtEnergia, txtGrasa, txtHidratos, txtProteina, txtFibra);
            }
        });
    }

    @FXML
    // Asignamos un alimento seleccionado a un paciente
    private void seleccionarAlimentoAPaciente() {
        Alimento alimentoSeleccionado = tablaAlimentos.getSelectionModel().getSelectedItem();

        if (alimentoSeleccionado == null) {
            mostrarAviso("Selecciona un alimento", "Elige un alimento o suplemento de la tabla antes de asignarlo.");
            return;
        }

        java.util.List<Paciente> pacientes = pacienteDAO.obtenerTodos();

        if (pacientes.isEmpty()) {
            mostrarAviso("No hay pacientes", "Crea un paciente antes de asignar alimentos.");
            return;
        }

        ListView<Paciente> listaPacientes = new ListView<>(FXCollections.observableArrayList(pacientes));
        listaPacientes.setPrefHeight(260);
        listaPacientes.setCellFactory(lista -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Paciente paciente, boolean empty) {
                super.updateItem(paciente, empty);

                if (empty || paciente == null) {
                    setText(null);
                } else {
                    setText(paciente.getNombreCompleto());
                }
            }
        });

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Seleccionar alimento a paciente");
        dialogo.getDialogPane().setContent(new VBox(12,
                new Label("Alimento: " + alimentoSeleccionado.getNombre()),
                new Label("Selecciona el paciente"),
                listaPacientes));
        dialogo.getDialogPane().getButtonTypes().addAll(
                new ButtonType("Asignar", ButtonBar.ButtonData.OK_DONE),
                ButtonType.CANCEL);

        dialogo.showAndWait().ifPresent(respuesta -> {
            Paciente pacienteSeleccionado = listaPacientes.getSelectionModel().getSelectedItem();

            if (respuesta.getButtonData() == ButtonBar.ButtonData.OK_DONE && pacienteSeleccionado != null) {
                if (pacienteAlimentoDAO.existeAsignacion(pacienteSeleccionado.getId(), alimentoSeleccionado.getId())) {
                    mostrarAviso("Alimento ya asignado", "Este alimento ya esta en la dieta del paciente.");
                } else if (pacienteAlimentoDAO.asignar(pacienteSeleccionado.getId(), alimentoSeleccionado.getId())) {
                    mostrarAviso("Alimento asignado", "El alimento se añadió a la dieta del paciente.");
                } else {
                    mostrarAviso("No se pudo asignar", "Revisa los datos e intentalo de nuevo.");
                }
            } else if (respuesta.getButtonData() == ButtonBar.ButtonData.OK_DONE) {
                mostrarAviso("Selecciona un paciente", "Elige un paciente de la lista antes de asignar.");
            }
        });
    }

    @FXML
    // Este método elimina el alimento o el suplemento seleccionado
    private void eliminarElemento() {
        Alimento seleccionado = tablaAlimentos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarAviso("Selecciona un elemento", "Elige un alimento o suplemento de la tabla antes de eliminar.");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Eliminar " + tipoActual.toLowerCase());
        alerta.setHeaderText("¿Eliminar este elemento?");
        alerta.setContentText(seleccionado.getNombre());

        if (alerta.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK
                && alimentoDAO.eliminar(seleccionado.getId())) {
            cargarAlimentos();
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
    private void irConfiguracion() {
        cambiarEscena("/vista/configuracion.fxml");
    }

    @FXML
    private void irRecetas() {
        cambiarEscena("/vista/recetas.fxml");
    }

    @FXML
    private void cerrarSesion() {
        cambiarEscena("/vista/login.fxml");
    }

    // aqui guarda los datos escritos en el formulario
    private void guardarDesdeFormulario(
            TextField txtNombre,
            TextField txtCantidad,
            ComboBox<String> comboUnidad,
            TextField txtEnergia,
            TextField txtGrasa,
            TextField txtHidratos,
            TextField txtProteina,
            TextField txtFibra) {

        if (txtNombre.getText().isBlank()) {
            mostrarAviso("Falta el nombre", "Escribe el nombre antes de guardar.");
            return;
        }

        Alimento alimento = new Alimento();
        alimento.setTipo(tipoActual);
        alimento.setNombre(txtNombre.getText().trim());
        alimento.setGrupo("");
        alimento.setCantidad(numero(txtCantidad.getText()));
        alimento.setUnidad(comboUnidad.getValue());
        alimento.setEnergia(numero(txtEnergia.getText()));
        alimento.setGrasa(numero(txtGrasa.getText()));
        alimento.setHidratosCarbono(numero(txtHidratos.getText()));
        alimento.setProteina(numero(txtProteina.getText()));
        alimento.setFibra(numero(txtFibra.getText()));

        if (alimentoDAO.guardar(alimento)) {
            cargarAlimentos();
        }
    }

    // Recargamos la tabla segun el tipo activo
    private void cargarAlimentos() {
        listaAlimentos = FXCollections.observableArrayList(alimentoDAO.obtenerPorTipo(tipoActual));
        tablaAlimentos.setItems(listaAlimentos);
        btnAgregar.setText("Agregar nuevo " + tipoActual.toLowerCase());
        btnEliminar.setText("Eliminar " + tipoActual.toLowerCase());

        String plural = "s";
        if (listaAlimentos.size() == 1) {
            plural = "";
        }
        labelEstado.setText(listaAlimentos.size() + " " + tipoActual.toLowerCase() + plural);
        filtrarAlimentos();
    }

    @FXML
    // para filtrar la tabla usando el texto del buscador
    private void filtrarAlimentos() {
        if (listaAlimentos == null) {
            return;
        }

        String texto = txtBuscarAlimento.getText().toLowerCase().trim();

        if (texto.isEmpty()) {
            tablaAlimentos.setItems(listaAlimentos);
            return;
        }

        ObservableList<Alimento> alimentosFiltrados = FXCollections.observableArrayList();

        for (Alimento alimento : listaAlimentos) {
            String nombre = alimento.getNombre();

            if (nombre != null && nombre.toLowerCase().contains(texto)) {
                alimentosFiltrados.add(alimento);
            }
        }

        tablaAlimentos.setItems(alimentosFiltrados);
    }

    private void marcarTabActiva() {
        if (TIPO_ALIMENTO.equals(tipoActual)) {
            btnAlimentos.setStyle(ESTILO_TAB_ACTIVA);
        } else {
            btnAlimentos.setStyle(ESTILO_TAB_INACTIVA);
        }

        if (TIPO_SUPLEMENTO.equals(tipoActual)) {
            btnSuplementos.setStyle(ESTILO_TAB_ACTIVA);
        } else {
            btnSuplementos.setStyle(ESTILO_TAB_INACTIVA);
        }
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

    // Método para sacar avisos de tipo informacion
    private void mostrarAviso(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    // Con esto Cambia a otra pantalla manteniendo la ventana actual
    private void cambiarEscena(String rutaFxml) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(rutaFxml));
            Stage ventana = (Stage) tablaAlimentos.getScene().getWindow();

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
