package com.nutriallin.controlador;

import com.nutriallin.dao.ConsultaDAO;
import com.nutriallin.dao.MedicionDAO;
import com.nutriallin.dao.PlanDieteticoDAO;
import com.nutriallin.dao.RecetaDAO;
import com.nutriallin.modelo.Consulta;
import com.nutriallin.modelo.Medicion;
import com.nutriallin.modelo.Paciente;
import com.nutriallin.modelo.PlanDietetico;
import com.nutriallin.modelo.Receta;
import com.nutriallin.util.ConfiguracionApp;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Logger;

// Controla el registro de una consulta nutricional
public class ConsultaControlador {

    private static final Logger logger = Logger.getLogger(ConsultaControlador.class.getName());

    @FXML
    private Label labelPaciente;
    @FXML
    private TextField txtFecha;
    @FXML
    private TextField txtMotivo;
    @FXML
    private TextField txtPeso;
    @FXML
    private TextField txtMasaMagra;
    @FXML
    private TextField txtMasaGrasa;
    @FXML
    private Label labelKcalRecomendadas;
    @FXML
    private TextField txtCintura;
    @FXML
    private TextField txtCadera;
    @FXML
    private TextArea txtDesayuno;
    @FXML
    private TextArea txtMediaManana;
    @FXML
    private TextArea txtComida;
    @FXML
    private TextArea txtMerienda;
    @FXML
    private TextArea txtCena;
    @FXML
    private TextArea txtSnacks;
    @FXML
    private TextField txtAgua;
    @FXML
    private TextArea txtActividadFisica;
    @FXML
    private TextArea txtHambreAnsiedad;
    @FXML
    private TextField txtDigestion;
    @FXML
    private TextField txtSueno;
    @FXML
    private TextArea txtObjetivo;
    @FXML
    private TextArea txtAdherencia;
    @FXML
    private TextArea txtObservaciones;
    @FXML
    private TextArea txtRecomendacionesPaciente;
    @FXML
    private TableView<PlanDietetico> tablaPlanConsulta;
    @FXML
    private TableColumn<PlanDietetico, String> colPlanDia;
    @FXML
    private TableColumn<PlanDietetico, String> colPlanTipoComida;
    @FXML
    private TableColumn<PlanDietetico, String> colPlanReceta;

    private Paciente paciente;
    private final ConsultaDAO consultaDAO = new ConsultaDAO();
    private final MedicionDAO medicionDAO = new MedicionDAO();
    private final RecetaDAO recetaDAO = new RecetaDAO();
    private final PlanDieteticoDAO planDieteticoDAO = new PlanDieteticoDAO();
    private final ObservableList<PlanDietetico> planConsulta = FXCollections.observableArrayList();

    @FXML
    // Prepara los campos y listas al abrir la consulta.
    private void initialize() {
        colPlanDia.setCellValueFactory(new PropertyValueFactory<>("diaSemana"));
        colPlanTipoComida.setCellValueFactory(new PropertyValueFactory<>("tipoComida"));
        colPlanReceta.setCellValueFactory(new PropertyValueFactory<>("nombreReceta"));
        tablaPlanConsulta.setItems(planConsulta);

        txtPeso.textProperty().addListener((observable, valorAnterior, valorNuevo) -> {
            actualizarKcalRecomendadas();
        });
    }

    // Recibe el paciente sobre el que se va a crear la consulta.
    public void recibirPaciente(Paciente paciente) {
        this.paciente = paciente;

        if (paciente == null) {
            return;
        }

        labelPaciente.setText("Paciente: " + paciente.getNombreCompleto());
        txtFecha.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

        if (paciente.getPesoInicial() == 0) {
            txtPeso.setText("");
        } else {
            txtPeso.setText(String.valueOf(paciente.getPesoInicial()));
        }

        txtMasaMagra.setText(textoNumero(paciente.getMasaMagra()));
        txtMasaGrasa.setText(textoNumero(paciente.getMasaGrasa()));
        actualizarKcalRecomendadas();
    }

    @FXML
    // Guarda la consulta, la medicion y el plan dietetico asociado.
    private void guardarConsulta() {
        if (paciente == null) {
            logger.warning("No hay paciente asociado a la consulta");
            return;
        }

        Consulta consulta = new Consulta();
        consulta.setPacienteId(paciente.getId());
        consulta.setFecha(txtFecha.getText());
        consulta.setMotivo(txtMotivo.getText());
        consulta.setPeso(convertirDouble(txtPeso.getText()));
        consulta.setDesayuno(txtDesayuno.getText());
        consulta.setMediaManana(txtMediaManana.getText());
        consulta.setComida(txtComida.getText());
        consulta.setMerienda(txtMerienda.getText());
        consulta.setCena(txtCena.getText());
        consulta.setSnacks(txtSnacks.getText());
        consulta.setAgua(txtAgua.getText());
        consulta.setActividadFisica(txtActividadFisica.getText());
        consulta.setHambreAnsiedad(txtHambreAnsiedad.getText());
        consulta.setDigestion(txtDigestion.getText());
        consulta.setSueno(txtSueno.getText());
        consulta.setObjetivo(txtObjetivo.getText());
        consulta.setAdherencia(txtAdherencia.getText());
        consulta.setObservaciones(txtObservaciones.getText());
        consulta.setRecomendaciones(txtRecomendacionesPaciente.getText());

        int consultaId = consultaDAO.guardarYObtenerId(consulta);

        if (consultaId > 0) {
            guardarPlanConsulta(consultaId);
            Medicion medicion = crearMedicionDesdeConsulta();

            if (!medicionDAO.guardar(medicion)) {
                logger.warning("Consulta guardada, pero hubo un error al guardar la medición");
            }

            volverPacientes();
        } else {
            logger.warning("Error al guardar consulta");
        }
    }

    @FXML
    // Anade una receta al plan temporal de la consulta
    private void agregarRecetaPlanConsulta() {
        List<Receta> recetas = recetaDAO.obtenerTodas();

        if (recetas.isEmpty()) {
            mostrarAviso("No hay recetas", "Crea una receta en la biblioteca antes de añadirla al plan.");
            return;
        }

        ComboBox<String> comboDia = new ComboBox<>(FXCollections.observableArrayList(
                "Lunes", "Martes", "Miercoles", "Jueves", "Viernes", "Sabado", "Domingo"));
        ComboBox<String> comboComida = new ComboBox<>(FXCollections.observableArrayList(
                "Desayuno", "Media mañana", "Comida", "Merienda", "Cena"));
        ComboBox<Receta> comboReceta = new ComboBox<>(FXCollections.observableArrayList(recetas));

        comboDia.setValue("Lunes");
        comboComida.setValue("Desayuno");
        comboReceta.setMaxWidth(Double.MAX_VALUE);
        comboReceta.setConverter(new StringConverter<>() {
            @Override
            public String toString(Receta receta) {
                if (receta == null) {
                    return "";
                }

                return receta.getNombre();
            }

            @Override
            public Receta fromString(String texto) {
                return null;
            }
        });

        VBox contenido = new VBox(10,
                new Label("Día de la semana"),
                comboDia,
                new Label("Tipo de comida"),
                comboComida,
                new Label("Receta"),
                comboReceta);
        contenido.setStyle("-fx-padding: 10;");

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Añadir receta al plan de la consulta");
        dialogo.getDialogPane().setContent(contenido);
        dialogo.getDialogPane().getButtonTypes().addAll(
                new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE),
                ButtonType.CANCEL);

        dialogo.showAndWait().ifPresent(respuesta -> {
            Receta recetaSeleccionada = comboReceta.getValue();

            if (respuesta.getButtonData() == ButtonBar.ButtonData.OK_DONE && recetaSeleccionada != null) {
                agregarPlanTemporal(comboDia.getValue(), comboComida.getValue(), recetaSeleccionada);
            } else if (respuesta.getButtonData() == ButtonBar.ButtonData.OK_DONE) {
                mostrarAviso("Selecciona una receta", "Elige una receta antes de guardar.");
            }
        });
    }

    @FXML
    // Quita una receta del plan antes de guardar la consulta
    private void eliminarRecetaPlanConsulta() {
        PlanDietetico planSeleccionado = tablaPlanConsulta.getSelectionModel().getSelectedItem();

        if (planSeleccionado == null) {
            mostrarAviso("Selecciona una receta", "Elige una receta del plan antes de eliminarla.");
            return;
        }

        planConsulta.remove(planSeleccionado);
    }

    private void agregarPlanTemporal(String diaSemana, String tipoComida, Receta receta) {
        for (PlanDietetico planExistente : planConsulta) {
            if (planExistente.getRecetaId() == receta.getId()
                    && textoIgual(planExistente.getDiaSemana(), diaSemana)
                    && textoIgual(planExistente.getTipoComida(), tipoComida)) {
                mostrarAviso("Receta duplicada", "Esa receta ya está añadida en ese día y comida.");
                return;
            }
        }

        PlanDietetico plan = new PlanDietetico();
        plan.setRecetaId(receta.getId());
        plan.setDiaSemana(diaSemana);
        plan.setTipoComida(tipoComida);
        plan.setNombreReceta(receta.getNombre());
        planConsulta.add(plan);
    }

    // Guarda en la base de datos el plan creado en la consult
    private void guardarPlanConsulta(int consultaId) {
        for (PlanDietetico plan : planConsulta) {
            if (!planDieteticoDAO.existeEnConsulta(
                    consultaId,
                    plan.getRecetaId(),
                    plan.getDiaSemana(),
                    plan.getTipoComida())) {

                plan.setPacienteId(paciente.getId());
                plan.setConsultaId(consultaId);
                planDieteticoDAO.guardar(plan);
            }
        }
    }

    private Medicion crearMedicionDesdeConsulta() {
        Medicion medicion = new Medicion();
        double peso = convertirDouble(txtPeso.getText());
        double imc = calcularImc(peso, paciente.getTalla());

        medicion.setPacienteId(paciente.getId());
        medicion.setFecha(txtFecha.getText());
        medicion.setSemana(calcularSiguienteSemana());
        medicion.setPeso(peso);
        medicion.setImc(imc);
        medicion.setMasaMagra(convertirDouble(txtMasaMagra.getText()));
        medicion.setMasaGrasa(convertirDouble(txtMasaGrasa.getText()));
        medicion.setCircunferenciaCintura(convertirDouble(txtCintura.getText()));
        medicion.setCircunferenciaCadera(convertirDouble(txtCadera.getText()));
        medicion.setKcalConsumir(calcularKcalRecomendadas(peso, imc));

        return medicion;
    }

    // Calcula la siguiente semana de seguimiento del paciente
    private int calcularSiguienteSemana() {
        int siguienteSemana = 1;
        java.util.List<Medicion> mediciones = medicionDAO.obtenerPorPaciente(paciente.getId());

        for (Medicion medicion : mediciones) {
            if (medicion.getSemana() >= siguienteSemana) {
                siguienteSemana = medicion.getSemana() + 1;
            }
        }

        return siguienteSemana;
    }

    @FXML
    private void volverPacientes() {
        cambiarEscena("/vista/pacientes.fxml");
    }

    @FXML
    private void irInicio() {
        cambiarEscena("/vista/principal.fxml");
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
        cambiarEscena("/vista/login.fxml");
    }

    @FXML
    private void irConfiguracion() {
        cambiarEscena("/vista/configuracion.fxml");
    }

    // Cambia de pantalla conservando el tamano de la ventana
    private void cambiarEscena(String rutaFxml) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(rutaFxml));
            Stage ventana = (Stage) labelPaciente.getScene().getWindow();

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

    private double convertirDouble(String texto) {
        try {
            if (texto == null || texto.isBlank()) {
                return 0;
            }

            return Double.parseDouble(texto.replace(",", "."));

        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // Calcula el IMC con el peso de la consulta.
    private double calcularImc(double peso, double talla) {

        if (peso <= 0 || talla <= 0) {
            return 0;
        }

        double imc = peso / (talla * talla);

        return Math.round(imc * 100.0) / 100.0;
    }

    // Actualiza las calorias recomendadas segun los datos actuales
    private void actualizarKcalRecomendadas() {
        if (paciente == null) {
            labelKcalRecomendadas.setText("Kcal recomendadas: -");
            return;
        }

        double peso = convertirDouble(txtPeso.getText());
        double imc = calcularImc(peso, paciente.getTalla());
        double kcal = calcularKcalRecomendadas(peso, imc);

        labelKcalRecomendadas.setText("Kcal recomendadas: " + numeroTexto(kcal));
    }

    // Estima las calorias recomendadas para la consulta.
    private double calcularKcalRecomendadas(double peso, double imc) {
        int edad = calcularEdad(paciente.getFechaNacimiento());

        if (peso <= 0 || imc <= 0 || edad <= 0) {
            return 0;
        }

        double kcal = peso * 24;
        kcal = kcal * factorEdad(edad);
        kcal = kcal * factorActividad(paciente.getActividadFisica());
        kcal = kcal * factorImc(imc);

        return Math.round(kcal);
    }

    private double factorEdad(int edad) {
        if (edad >= 65) {
            return 0.85;
        } else if (edad >= 50) {
            return 0.90;
        } else if (edad >= 30) {
            return 0.95;
        } else {
            return 1;
        }
    }

    private double factorActividad(String actividad) {
        if ("Ligera".equals(actividad)) {
            return 1.35;
        } else if ("Moderada".equals(actividad)) {
            return 1.55;
        } else if ("Alta".equals(actividad)) {
            return 1.75;
        } else if ("Muy alta".equals(actividad)) {
            return 1.9;
        } else {
            return 1.2;
        }
    }

    private double factorImc(double imc) {
        if (imc >= 30) {
            return 0.85;
        } else if (imc >= 25) {
            return 0.90;
        } else if (imc < 18.5) {
            return 1.10;
        } else {
            return 1;
        }
    }

    private int calcularEdad(String fechaNacimiento) {
        try {
            if (fechaNacimiento == null || fechaNacimiento.isBlank()) {
                return 0;
            }

            java.time.format.DateTimeFormatter formato = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
            java.time.LocalDate fecha = java.time.LocalDate.parse(fechaNacimiento.trim(), formato);

            return java.time.Period.between(fecha, java.time.LocalDate.now()).getYears();

        } catch (Exception e) {
            return 0;
        }
    }

    private String numeroTexto(double valor) {
        if (valor == 0) {
            return "-";
        } else {
            return String.valueOf(valor);
        }
    }

    private String textoNumero(double valor) {
        if (valor == 0) {
            return "";
        } else {
            return String.valueOf(valor);
        }
    }

    private boolean textoIgual(String primero, String segundo) {
        if (primero == null && segundo == null) {
            return true;
        }

        if (primero == null || segundo == null) {
            return false;
        }

        return primero.equals(segundo);
    }

    private void mostrarAviso(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
