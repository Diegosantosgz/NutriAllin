package com.nutriallin.controlador;

import com.nutriallin.dao.ConsultaDAO;
import com.nutriallin.dao.ConsultaProgramadaDAO;
import com.nutriallin.dao.PacienteDAO;
import com.nutriallin.modelo.ConsultaProgramada;
import com.nutriallin.modelo.Paciente;
import com.nutriallin.util.ConfiguracionApp;
import com.nutriallin.util.SesionUsuario;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Set;

// Controla el panel principal con resumen, citas y accesos rapidos
public class PrincipalControlador implements Initializable {

    @FXML
    private Label labelUsuario;
    @FXML
    private Label labelInicialesProxima;
    @FXML
    private Label labelProximaNombre;
    @FXML
    private Label labelProximaFecha;
    @FXML
    private Label labelPacientesTotales;
    @FXML
    private Label labelConsultasCompletadas;
    @FXML
    private Label labelPacientesConCita;
    @FXML
    private Label labelConsultasPendientes;
    @FXML
    private ListView<ConsultaProgramada> listaConsultas;
    @FXML
    private VBox panelTextoProxima;

    private final PacienteDAO pacienteDAO = new PacienteDAO();
    private final ConsultaDAO consultaDAO = new ConsultaDAO();
    private final ConsultaProgramadaDAO consultaProgramadaDAO = new ConsultaProgramadaDAO();
    private final DateTimeFormatter formatoDb = DateTimeFormatter.ISO_LOCAL_DATE;
    private final DateTimeFormatter formatoVista = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    // Prepara el panel principal al abrir la pantalla
    public void initialize(URL url, ResourceBundle rb) {
        cargarUsuarioActivo();
        prepararTarjetaProxima();
        prepararListaConsultas();
        cargarPanelPrincipal();
    }

    // Muestra el nombre del usuario arriba en la cabecera
    public void cargarUsuario(String nombreUsuario) {
        labelUsuario.setText("Hola " + nombreUsuario + "!");
    }

    // Muestra el usuario guardado cuando se vuelve al inicio desde otra pantalla
    private void cargarUsuarioActivo() {
        String nombreUsuario = SesionUsuario.getNombreUsuario();

        if (nombreUsuario != null && !nombreUsuario.isBlank()) {
            cargarUsuario(nombreUsuario);
        }
    }

    private void prepararTarjetaProxima() {
        if (panelTextoProxima != null && panelTextoProxima.getChildren().size() > 2) {
            panelTextoProxima.getChildren().remove(1);
        }
    }

    // Configura como se ven las proximas consultas
    private void prepararListaConsultas() {
        listaConsultas.setPlaceholder(new Label("No hay consultas proximas"));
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
    }

    // Carga pacientes, citas y indicadores del inicio
    private void cargarPanelPrincipal() {
        String hoy = LocalDate.now().format(formatoDb);
        List<ConsultaProgramada> proximasConsultas = consultaProgramadaDAO.obtenerProximas(hoy, 8);
        List<Paciente> pacientes = pacienteDAO.obtenerTodos();

        listaConsultas.setItems(FXCollections.observableArrayList(proximasConsultas));
        cargarProximaConsulta(proximasConsultas);
        cargarIndicadores(pacientes, proximasConsultas);
    }

    // Aqui mostramos la cita mas cercana en la tarjeta principal (la del inicio)
    private void cargarProximaConsulta(List<ConsultaProgramada> proximasConsultas) {
        if (proximasConsultas.isEmpty()) {
            labelInicialesProxima.setText("NA");
            labelProximaNombre.setText("Sin consulta programada");
            labelProximaFecha.setText("Agenda una consulta para verla aqui");
            return;
        }

        ConsultaProgramada proxima = proximasConsultas.get(0);
        labelInicialesProxima.setText(iniciales(proxima.getNombrePaciente()));
        labelProximaNombre.setText(proxima.getNombrePaciente());
        labelProximaFecha.setText(textoFechaHora(proxima));
    }

    // Calcula los numeros que aparecen en las tarjetas de resumen
    private void cargarIndicadores(List<Paciente> pacientes, List<ConsultaProgramada> proximasConsultas) {
        int pacientesTotales = pacientes.size();
        int consultasCompletadas = consultaDAO.contarTodas();
        int pacientesConCita = contarPacientesConCita(proximasConsultas);

        labelPacientesTotales.setText(String.valueOf(pacientesTotales));
        labelConsultasCompletadas.setText(String.valueOf(consultasCompletadas));
        labelPacientesConCita.setText(String.valueOf(pacientesConCita));
        labelConsultasPendientes.setText(String.valueOf(proximasConsultas.size()));
    }

    private int contarPacientesConCita(List<ConsultaProgramada> proximasConsultas) {
        Set<Integer> pacientesConCita = new HashSet<>();

        for (ConsultaProgramada consulta : proximasConsultas) {
            if (consulta.getPacienteId() > 0) {
                pacientesConCita.add(consulta.getPacienteId());
            }
        }

        return pacientesConCita.size();
    }

    private String iniciales(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            return "NA";
        }

        String[] partes = nombreCompleto.trim().split("\\s+");
        String iniciales = "";

        for (String parte : partes) {
            if (!parte.isBlank() && iniciales.length() < 2) {
                iniciales = iniciales + parte.substring(0, 1).toUpperCase();
            }
        }

        if (iniciales.isBlank()) {
            return "NA";
        }

        return iniciales;
    }

    private String textoFechaHora(ConsultaProgramada consulta) {
        String fecha = formatearFecha(consulta.getFecha());
        String hora = consulta.getHora();

        if (hora == null || hora.isBlank()) {
            return fecha;
        }

        return fecha + " | " + hora;
    }

    private String formatearFecha(String fecha) {
        try {
            return LocalDate.parse(fecha, formatoDb).format(formatoVista);
        } catch (Exception e) {
            return fecha;
        }
    }

    @FXML
    // Cierra la sesion y vuelve al login
    private void cerrarSesion(ActionEvent event) {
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

    @FXML
    // Abre la ficha para crear un paciente nuevo
    private void nuevoPaciente() {
        cambiarEscena("/vista/ficha_paciente.fxml");
    }

    @FXML
    // Permite crear una consulta desde el acceso rapido
    private void crearConsultaRapida() {
        List<Paciente> pacientes = pacienteDAO.obtenerTodos();

        if (pacientes.isEmpty()) {
            mostrarAviso("No hay pacientes", "Crea un paciente antes de registrar una consulta.");
            return;
        }

        if (pacientes.size() == 1) {
            abrirConsulta(pacientes.get(0));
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
                }

                return paciente.getNombreCompleto();
            }

            @Override
            public Paciente fromString(String texto) {
                return null;
            }
        });

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Crear consulta");
        dialogo.getDialogPane().setContent(new VBox(12, new Label("Paciente"), comboPacientes));
        dialogo.getDialogPane().getButtonTypes().addAll(
                new ButtonType("Continuar", ButtonBar.ButtonData.OK_DONE),
                ButtonType.CANCEL);

        dialogo.showAndWait().ifPresent(respuesta -> {
            Paciente pacienteSeleccionado = comboPacientes.getValue();

            if (respuesta.getButtonData() == ButtonBar.ButtonData.OK_DONE && pacienteSeleccionado != null) {
                abrirConsulta(pacienteSeleccionado);
            } else if (respuesta.getButtonData() == ButtonBar.ButtonData.OK_DONE) {
                mostrarAviso("Selecciona un paciente", "Elige un paciente antes de crear la consulta.");
            }
        });
    }

    // Abre la pantalla de consulta para el paciente elegido
    private void abrirConsulta(Paciente paciente) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/vista/consulta.fxml"));
            Stage ventana = (Stage) labelUsuario.getScene().getWindow();

            Scene escena = new Scene(
                    cargador.load(),
                    ventana.getScene().getWidth(),
                    ventana.getScene().getHeight());

            ConfiguracionApp.aplicar(escena);
            ConsultaControlador controlador = cargador.getController();
            controlador.recibirPaciente(paciente);
            ventana.setScene(escena);
            ventana.setMaximized(true);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void mostrarAviso(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    // Cambia a otra pantalla manteniendo el tamaño de la ventana
    private void cambiarEscena(String rutaFxml) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(rutaFxml));

            Stage ventana = (Stage) labelUsuario.getScene().getWindow();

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
    private void irPacientes() {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/vista/pacientes.fxml"));

            Stage ventana = (Stage) labelUsuario.getScene().getWindow();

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
    private void irAgenda() {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/vista/agenda.fxml"));

            Stage ventana = (Stage) labelUsuario.getScene().getWindow();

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
    private void irAlimentos() {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/vista/alimentos.fxml"));

            Stage ventana = (Stage) labelUsuario.getScene().getWindow();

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
    private void irRecetas() {
        cambiarEscena("/vista/recetas.fxml");
    }

    @FXML
    private void irConfiguracion() {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/vista/configuracion.fxml"));

            Stage ventana = (Stage) labelUsuario.getScene().getWindow();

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
