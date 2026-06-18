package com.nutriallin.controlador;

import com.nutriallin.dao.ConsultaProgramadaDAO;
import com.nutriallin.dao.PacienteDAO;
import com.nutriallin.modelo.ConsultaProgramada;
import com.nutriallin.modelo.Paciente;
import com.nutriallin.util.ConfiguracionApp;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.TextField;
import javafx.scene.control.ListView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.net.URL;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

// Controla la agenda semanal de consultas
public class AgendaControlador implements Initializable {

    @FXML
    private Label labelRangoSemana;
    @FXML
    private DatePicker selectorFechaSemana;
    @FXML
    private GridPane gridCalendario;
    @FXML
    private Label labelProximaNombre;
    @FXML
    private Label labelProximaFecha;

    private LocalDate inicioSemana;
    private boolean actualizandoSelectorFecha;

    private final PacienteDAO pacienteDAO = new PacienteDAO();
    private final ConsultaProgramadaDAO consultaProgramadaDAO = new ConsultaProgramadaDAO();
    private final DateTimeFormatter formatoDb = DateTimeFormatter.ISO_LOCAL_DATE;
    private final DateTimeFormatter formatoVista = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    // Prepara la semana actual y carga las citas
    public void initialize(URL url, ResourceBundle rb) {
        inicioSemana = LocalDate.now().with(DayOfWeek.MONDAY);
        cargarAgenda();
    }

    @FXML
    // Esto crea una nueva cita en la agenda
    private void establecerNuevaConsulta() {
        List<Paciente> pacientes = pacienteDAO.obtenerTodos();

        if (pacientes.isEmpty()) {
            mostrarAviso("No hay pacientes guardados", "Crea un paciente antes de programar una consulta.");
            return;
        }

        ComboBox<Paciente> comboPacientes = new ComboBox<>(FXCollections.observableArrayList(pacientes));
        comboPacientes.setMaxWidth(Double.MAX_VALUE);
        comboPacientes.setPromptText("Selecciona paciente");
        comboPacientes.setConverter(new StringConverter<>() {
            @Override
            public String toString(Paciente paciente) {
                if (paciente == null) {
                    return "";
                } else {
                    return paciente.getNombreCompleto();
                }
            }

            @Override
            public Paciente fromString(String texto) {
                return null;
            }
        });

        DatePicker selectorFecha = new DatePicker(LocalDate.now());
        selectorFecha.setMaxWidth(Double.MAX_VALUE);

        TextField txtHora = new TextField();
        txtHora.setPromptText("HH:mm");
        txtHora.setText("09:00");
        txtHora.setMaxWidth(Double.MAX_VALUE);

        VBox contenido = new VBox(12,
                new Label("Paciente"),
                comboPacientes,
                new Label("Fecha"),
                selectorFecha,
                new Label("Hora"),
                txtHora);
        contenido.setStyle("-fx-padding: 10;");

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Establecer nueva consulta");
        dialogo.getDialogPane().setContent(contenido);
        dialogo.getDialogPane().getButtonTypes().addAll(
                new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE),
                ButtonType.CANCEL);

        dialogo.showAndWait().ifPresent(respuesta -> {
            if (respuesta.getButtonData() == ButtonBar.ButtonData.OK_DONE) {
                guardarConsultaProgramada(comboPacientes.getValue(), selectorFecha.getValue(), txtHora.getText());
            }
        });
    }

    @FXML
    // Elimina la cita seleccionada de la semana
    private void eliminarConsulta() {
        LocalDate finSemana = inicioSemana.plusDays(6);
        List<ConsultaProgramada> consultas = consultaProgramadaDAO.obtenerEntreFechas(
                inicioSemana.format(formatoDb),
                finSemana.format(formatoDb));

        if (consultas.isEmpty()) {
            mostrarAviso("No hay consultas", "No hay consultas programadas en esta semana.");
            return;
        }

        ListView<ConsultaProgramada> listaConsultas = new ListView<>(FXCollections.observableArrayList(consultas));
        listaConsultas.setPrefHeight(260);
        listaConsultas.setCellFactory(lista -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(ConsultaProgramada consulta, boolean empty) {
                super.updateItem(consulta, empty);
                if (empty || consulta == null) {
                    setText(null);
                } else {
                    setText(consulta.getNombrePaciente() + " - " + textoFechaHora(consulta));
                }
            }
        });

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Eliminar consulta");
        dialogo.getDialogPane()
                .setContent(new VBox(12, new Label("Selecciona la consulta que quieres eliminar"), listaConsultas));
        dialogo.getDialogPane().getButtonTypes().addAll(
                new ButtonType("Eliminar", ButtonBar.ButtonData.OK_DONE),
                ButtonType.CANCEL);

        dialogo.showAndWait().ifPresent(respuesta -> {
            ConsultaProgramada seleccionada = listaConsultas.getSelectionModel().getSelectedItem();

            if (respuesta.getButtonData() == ButtonBar.ButtonData.OK_DONE && seleccionada != null) {
                confirmarYEliminar(seleccionada);
            } else if (respuesta.getButtonData() == ButtonBar.ButtonData.OK_DONE) {
                mostrarAviso("Selecciona una consulta", "Elige una consulta de la lista antes de eliminar.");
            }
        });
    }

    @FXML
    private void semanaAnterior() {
        inicioSemana = inicioSemana.minusWeeks(1);
        cargarAgenda();
    }

    @FXML
    private void semanaSiguiente() {
        inicioSemana = inicioSemana.plusWeeks(1);
        cargarAgenda();
    }

    @FXML
    private void irHoy() {
        inicioSemana = LocalDate.now().with(DayOfWeek.MONDAY);
        cargarAgenda();
    }

    @FXML
    private void seleccionarFechaSemana() {
        if (actualizandoSelectorFecha) {
            return;
        }

        LocalDate fechaSeleccionada = selectorFechaSemana.getValue();
        if (fechaSeleccionada == null) {
            return;
        }

        inicioSemana = fechaSeleccionada.with(DayOfWeek.MONDAY);
        cargarAgenda();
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
    private void irAlimentos() {
        cambiarEscena("/vista/alimentos.fxml");
    }

    @FXML
    private void irRecetas() {
        cambiarEscena("/vista/recetas.fxml");
    }

    @FXML
    private void irConfiguracion() {
        cambiarEscena("/vista/configuracion.fxml");
    }

    @FXML
    private void cerrarSesion() {
        cambiarEscena("/vista/login.fxml");
    }

    // Para guardar la cita programada con paciente, fecha y hora
    private void guardarConsultaProgramada(Paciente paciente, LocalDate fecha, String hora) {
        if (paciente == null || fecha == null || !horaValida(hora)) {
            mostrarAviso("Faltan datos", "Selecciona un paciente, una fecha y una hora con formato HH:mm.");
            return;
        }

        ConsultaProgramada consulta = new ConsultaProgramada();
        consulta.setPacienteId(paciente.getId());
        consulta.setFecha(fecha.format(formatoDb));
        consulta.setHora(hora.trim());

        if (consultaProgramadaDAO.guardar(consulta)) {
            inicioSemana = fecha.with(DayOfWeek.MONDAY);
            cargarAgenda();
        }
    }

    private void confirmarYEliminar(ConsultaProgramada consulta) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Eliminar consulta");
        alerta.setHeaderText("¿Eliminar esta consulta de la agenda?");
        alerta.setContentText(consulta.getNombrePaciente() + " - " + textoFechaHora(consulta));

        ButtonType resultado = alerta.showAndWait().orElse(ButtonType.CANCEL);

        if (resultado == ButtonType.OK && consultaProgramadaDAO.eliminar(consulta.getId())) {
            cargarAgenda();
        }
    }

    // Esto recarga los dias de la semana y sus citas
    private void cargarAgenda() {
        LocalDate finSemana = inicioSemana.plusDays(6);
        labelRangoSemana.setText(inicioSemana.format(formatoVista) + " - " + finSemana.format(formatoVista));
        sincronizarSelectorFecha();

        List<ConsultaProgramada> consultas = consultaProgramadaDAO.obtenerEntreFechas(
                inicioSemana.format(formatoDb),
                finSemana.format(formatoDb));

        Map<String, List<ConsultaProgramada>> consultasPorFecha = consultas.stream()
                .collect(Collectors.groupingBy(ConsultaProgramada::getFecha));

        gridCalendario.getChildren().clear();

        for (int i = 0; i < 7; i++) {
            LocalDate fecha = inicioSemana.plusDays(i);
            VBox dia = crearColumnaDia(fecha, consultasPorFecha.get(fecha.format(formatoDb)));
            gridCalendario.add(dia, i, 0);
        }

        cargarProximaConsulta();
    }

    private void sincronizarSelectorFecha() {
        actualizandoSelectorFecha = true;
        selectorFechaSemana.setValue(inicioSemana);
        actualizandoSelectorFecha = false;
    }

    private VBox crearColumnaDia(LocalDate fecha, List<ConsultaProgramada> consultas) {
        VBox columna = new VBox(10);
        columna.setMinWidth(120);
        columna.setStyle("-fx-background-color: white; -fx-border-color: #e0e6ef; -fx-padding: 12;");

        Label cabecera = new Label(nombreDia(fecha) + " " + fecha.getDayOfMonth());
        String colorCabecera;
        if (fecha.equals(LocalDate.now())) {
            colorCabecera = "#0b63ce";
        } else {
            colorCabecera = "#111827";
        }
        cabecera.setStyle("-fx-font-weight: bold; -fx-text-fill: " + colorCabecera + ";");

        VBox citas = new VBox(8);
        citas.setMinHeight(410);

        if (consultas != null) {
            for (ConsultaProgramada consulta : consultas) {
                citas.getChildren().add(crearTarjetaConsulta(consulta));
            }
        }

        Pane separador = new Pane();
        separador.setMinHeight(1);
        separador.setStyle("-fx-background-color: #e5eaf2;");

        columna.getChildren().addAll(cabecera, separador, citas);
        return columna;
    }

    private VBox crearTarjetaConsulta(ConsultaProgramada consulta) {
        Label nombre = new Label(consulta.getNombrePaciente());
        nombre.setStyle("-fx-font-weight: bold; -fx-text-fill: #0f356b;");

        Label fecha = new Label(textoFechaHora(consulta));
        fecha.setStyle("-fx-font-size: 11px; -fx-text-fill: #667085;");

        VBox tarjeta = new VBox(4, nombre, fecha);
        tarjeta.setStyle(
                "-fx-background-color: #eaf2ff; -fx-border-color: #93c5fd; -fx-background-radius: 8; -fx-border-radius: 8; -fx-padding: 10;");
        return tarjeta;
    }

    // Mostramos la proxima cita en la parte superior
    private void cargarProximaConsulta() {
        ConsultaProgramada proxima = consultaProgramadaDAO.obtenerProxima(LocalDate.now().format(formatoDb));

        if (proxima == null) {
            labelProximaNombre.setText("Sin consultas pendientes");
            labelProximaFecha.setText("Programa una consulta para verla aqui");
            return;
        }

        labelProximaNombre.setText(proxima.getNombrePaciente());
        labelProximaFecha.setText(textoFechaHora(proxima));
    }

    private String nombreDia(LocalDate fecha) {
        return switch (fecha.getDayOfWeek()) {
            case MONDAY -> "lun";
            case TUESDAY -> "mar";
            case WEDNESDAY -> "mie";
            case THURSDAY -> "jue";
            case FRIDAY -> "vie";
            case SATURDAY -> "sab";
            case SUNDAY -> "dom";
        };
    }

    private String formatearFecha(String fecha) {
        try {
            return LocalDate.parse(fecha, formatoDb).format(formatoVista);
        } catch (Exception e) {
            return fecha;
        }
    }

    private String textoFechaHora(ConsultaProgramada consulta) {
        String hora = consulta.getHora();
        String fecha = formatearFecha(consulta.getFecha());

        if (hora == null || hora.isBlank()) {
            return fecha;
        }

        return fecha + " | " + hora;
    }

    private boolean horaValida(String hora) {
        return hora != null && hora.trim().matches("([01]\\d|2[0-3]):[0-5]\\d");
    }

    private void mostrarAviso(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    // Cambiamos a otra pantalla manteniendo la configuracion visual
    private void cambiarEscena(String rutaFxml) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(rutaFxml));
            Stage ventana = (Stage) labelRangoSemana.getScene().getWindow();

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
