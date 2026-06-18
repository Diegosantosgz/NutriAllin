package com.nutriallin.controlador;

import com.nutriallin.dao.MedicionDAO;
import com.nutriallin.dao.PacienteDAO;
import com.nutriallin.dao.DatoAnaliticoDAO;
import com.nutriallin.dao.ConsultaDAO;
import com.nutriallin.dao.PacienteAlimentoDAO;
import com.nutriallin.dao.PlanDieteticoDAO;
import com.nutriallin.modelo.Alimento;
import com.nutriallin.modelo.DatoAnalitico;
import com.nutriallin.modelo.Consulta;
import com.nutriallin.modelo.Medicion;
import com.nutriallin.modelo.Paciente;
import com.nutriallin.modelo.PlanDietetico;
import com.nutriallin.util.ConfiguracionApp;
import com.nutriallin.util.DocumentacionPacienteEditable;
import com.nutriallin.util.DocumentacionPacientePdf;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Logger;

// Controla el listado y la ficha completa de pacientes
public class PacientesControlador implements Initializable {

    private static final Logger logger = Logger.getLogger(PacientesControlador.class.getName());

    @FXML
    private TextField txtBuscarPaciente;
    @FXML
    private TableView<Paciente> tablaPacientes;
    @FXML
    private TableColumn<Paciente, String> colNombre;
    @FXML
    private TableColumn<Paciente, String> colEdad;
    @FXML
    private TableColumn<Paciente, String> colUltimaConsulta;

    @FXML
    private VBox panelResumen;
    @FXML
    private VBox panelMediciones;
    @FXML
    private VBox panelConsultas;
    @FXML
    private VBox panelHistorial;
    @FXML
    private VBox panelPlan;
    @FXML
    private VBox panelPlanDietetico;
    @FXML
    private VBox panelProgreso;
    @FXML
    private VBox panelDocumentos;

    @FXML
    private Button btnResumen;
    @FXML
    private Button btnMediciones;
    @FXML
    private Button btnConsultas;
    @FXML
    private Button btnHistorial;
    @FXML
    private Button btnPlan;
    @FXML
    private Button btnPlanDietetico;
    @FXML
    private Button btnProgreso;
    @FXML
    private Button btnDocumentos;

    @FXML
    private Label labelNombrePaciente;
    @FXML
    private Label labelIniciales;
    @FXML
    private Label labelDni;
    @FXML
    private Label labelTelefono;
    @FXML
    private Label labelCorreo;
    @FXML
    private Label labelFechaNacimientoResumen;
    @FXML
    private Label labelEstadoCivil;
    @FXML
    private Label labelNacionalidad;
    @FXML
    private Label labelDireccion;
    @FXML
    private Label labelCodigoPostal;
    @FXML
    private Label labelTensionArterialResumen;
    @FXML
    private Label labelTalla;
    @FXML
    private Label labelMasaGrasa;
    @FXML
    private Label labelMasaMagra;
    @FXML
    private Label labelPeso;
    @FXML
    private Label labelImc;
    @FXML
    private Label labelFechaConsulta;
    @FXML
    private Label labelMotivoConsulta;
    @FXML
    private Label labelObjetivoPrincipal;
    @FXML
    private Label labelImcIdealResumen;
    @FXML
    private Label labelPesoObjetivo;
    @FXML
    private Label labelKcalObjetivoResumen;
    @FXML
    private Label labelHistorialPatologias;
    @FXML
    private Label labelHistorialMedicacion;
    @FXML
    private Label labelHistorialAntecedentes;
    @FXML
    private Label labelHistorialFumador;
    @FXML
    private Label labelHistorialFrecuenciaFumador;
    @FXML
    private Label labelHistorialAlergias;

    @FXML
    private Label labelPesoMediciones;
    @FXML
    private Label labelTallaMediciones;
    @FXML
    private Label labelImcMediciones;
    @FXML
    private Label labelMasaGrasaMediciones;
    @FXML
    private Label labelMasaMagraMediciones;
    @FXML
    private Label labelCinturaMediciones;
    @FXML
    private Label labelCaderaMediciones;
    @FXML
    private Label labelMusloMediciones;
    @FXML
    private Label labelPiernaMediciones;
    @FXML
    private Label labelPliegueBicepsMediciones;
    @FXML
    private Label labelPliegueTricepsMediciones;
    @FXML
    private Label labelPliegueSubescapularMediciones;
    @FXML
    private Label labelPliegueSuprailiacoMediciones;

    @FXML
    private TableView<Consulta> tablaConsultasRecientes;
    @FXML
    private TableColumn<Consulta, String> colFechaConsultaResumen;
    @FXML
    private TableColumn<Consulta, String> colMotivoConsultaResumen;
    @FXML
    private TableColumn<Consulta, String> colPesoConsultaResumen;
    @FXML
    private TableColumn<Consulta, String> colNotasConsultaResumen;
    @FXML
    private TableView<Consulta> tablaConsultas;
    @FXML
    private TableColumn<Consulta, String> colFechaConsulta;
    @FXML
    private TableColumn<Consulta, String> colMotivoConsultaTabla;
    @FXML
    private TableColumn<Consulta, String> colPesoConsultaTabla;
    @FXML
    private TableColumn<Consulta, String> colObjetivoConsulta;
    @FXML
    private TableColumn<Consulta, String> colObservacionesConsulta;
    @FXML
    private Label labelConsultaDesayuno;
    @FXML
    private Label labelConsultaMediaManana;
    @FXML
    private Label labelConsultaComida;
    @FXML
    private Label labelConsultaMerienda;
    @FXML
    private Label labelConsultaCena;
    @FXML
    private Label labelConsultaSnacks;
    @FXML
    private Label labelConsultaAgua;
    @FXML
    private Label labelConsultaActividad;
    @FXML
    private Label labelConsultaHambre;
    @FXML
    private Label labelConsultaDigestion;
    @FXML
    private Label labelConsultaSueno;
    @FXML
    private Label labelConsultaAdherencia;
    @FXML
    private TableView<Medicion> tablaMediciones;
    @FXML
    private TableColumn<Medicion, String> colFechaMedicion;
    @FXML
    private TableColumn<Medicion, Integer> colSemanaMedicion;
    @FXML
    private TableColumn<Medicion, Double> colPesoMedicion;
    @FXML
    private TableColumn<Medicion, Double> colImcMedicion;
    @FXML
    private TableColumn<Medicion, Double> colMasaGrasaMedicion;
    @FXML
    private TableColumn<Medicion, Double> colMasaMagraMedicion;
    @FXML
    private TableColumn<Medicion, Double> colKcalMedicion;
    @FXML
    private TableColumn<Medicion, Double> colCinturaMedicion;
    @FXML
    private TableColumn<Medicion, Double> colCaderaMedicion;
    @FXML
    private TableView<Alimento> tablaAlimentosPaciente;
    @FXML
    private TableColumn<Alimento, String> colAlimentoPacienteNombre;
    @FXML
    private TableColumn<Alimento, Double> colAlimentoPacienteEnergia;
    @FXML
    private TableColumn<Alimento, Double> colAlimentoPacienteProteina;
    @FXML
    private TableColumn<Alimento, Double> colAlimentoPacienteHidratos;
    @FXML
    private TableColumn<Alimento, Double> colAlimentoPacienteGrasa;
    @FXML
    private TableColumn<Alimento, Double> colAlimentoPacienteFibra;
    @FXML
    private PieChart graficoAlimentosPaciente;
    @FXML
    private TableView<PlanDietetico> tablaPlanDietetico;
    @FXML
    private TableColumn<PlanDietetico, String> colPlanFecha;
    @FXML
    private TableColumn<PlanDietetico, String> colPlanDia;
    @FXML
    private TableColumn<PlanDietetico, String> colPlanTipoComida;
    @FXML
    private TableColumn<PlanDietetico, String> colPlanReceta;
    @FXML
    private BarChart<String, Number> graficoPesoProgreso;
    @FXML
    private CategoryAxis ejeSemanaProgreso;
    @FXML
    private NumberAxis ejePesoProgreso;
    @FXML
    private Label labelProgresoEstado;

    private ObservableList<Paciente> listaPacientes;

    private final PacienteDAO pacienteDAO = new PacienteDAO();
    private final MedicionDAO medicionDAO = new MedicionDAO();
    private final DatoAnaliticoDAO datoAnaliticoDAO = new DatoAnaliticoDAO();
    private final ConsultaDAO consultaDAO = new ConsultaDAO();
    private final PacienteAlimentoDAO pacienteAlimentoDAO = new PacienteAlimentoDAO();
    private final PlanDieteticoDAO planDieteticoDAO = new PlanDieteticoDAO();

    private static final String estiloTabActiva = "-fx-background-color: transparent; -fx-text-fill: #0b63ce; -fx-font-weight: bold;";
    private static final String estiloTabInactiva = "-fx-background-color: transparent; -fx-text-fill: #667085;";

    @Override
    // Preparamos las  tablas, paneles y  los datos al abrir pacientes
    public void initialize(URL url, ResourceBundle rb) {
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombreCompleto"));
        colEdad.setCellValueFactory(new PropertyValueFactory<>("edadTexto"));
        colUltimaConsulta.setCellValueFactory(new PropertyValueFactory<>("ultimaConsultaTexto"));

        colFechaMedicion.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colSemanaMedicion.setCellValueFactory(new PropertyValueFactory<>("semana"));
        colPesoMedicion.setCellValueFactory(new PropertyValueFactory<>("peso"));
        colImcMedicion.setCellValueFactory(new PropertyValueFactory<>("imc"));
        colMasaGrasaMedicion.setCellValueFactory(new PropertyValueFactory<>("masaGrasa"));
        colMasaMagraMedicion.setCellValueFactory(new PropertyValueFactory<>("masaMagra"));
        colKcalMedicion.setCellValueFactory(new PropertyValueFactory<>("kcalConsumir"));
        colCinturaMedicion.setCellValueFactory(new PropertyValueFactory<>("circunferenciaCintura"));
        colCaderaMedicion.setCellValueFactory(new PropertyValueFactory<>("circunferenciaCadera"));

        colFechaConsultaResumen.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colMotivoConsultaResumen.setCellValueFactory(new PropertyValueFactory<>("motivo"));
        colPesoConsultaResumen.setCellValueFactory(new PropertyValueFactory<>("pesoTexto"));
        colNotasConsultaResumen.setCellValueFactory(new PropertyValueFactory<>("notasResumen"));
        colFechaConsulta.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colMotivoConsultaTabla.setCellValueFactory(new PropertyValueFactory<>("motivo"));
        colPesoConsultaTabla.setCellValueFactory(new PropertyValueFactory<>("pesoTexto"));
        colObjetivoConsulta.setCellValueFactory(new PropertyValueFactory<>("objetivo"));
        colObservacionesConsulta.setCellValueFactory(new PropertyValueFactory<>("observaciones"));
        colAlimentoPacienteNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colAlimentoPacienteEnergia.setCellValueFactory(new PropertyValueFactory<>("energia"));
        colAlimentoPacienteProteina.setCellValueFactory(new PropertyValueFactory<>("proteina"));
        colAlimentoPacienteHidratos.setCellValueFactory(new PropertyValueFactory<>("hidratosCarbono"));
        colAlimentoPacienteGrasa.setCellValueFactory(new PropertyValueFactory<>("grasa"));
        colAlimentoPacienteFibra.setCellValueFactory(new PropertyValueFactory<>("fibra"));
        colPlanFecha.setCellValueFactory(new PropertyValueFactory<>("fechaConsulta"));
        colPlanDia.setCellValueFactory(new PropertyValueFactory<>("diaSemana"));
        colPlanTipoComida.setCellValueFactory(new PropertyValueFactory<>("tipoComida"));
        colPlanReceta.setCellValueFactory(new PropertyValueFactory<>("nombreReceta"));
        configurarGraficoProgreso();

        cargarPacientes();
        mostrarResumen();

        tablaPacientes.getSelectionModel().selectedItemProperty().addListener(
                (observable, pacienteAnterior, pacienteSeleccionado) -> {
                    if (pacienteSeleccionado != null) {
                        mostrarPaciente(pacienteSeleccionado);
                    }
                });

        tablaConsultas.getSelectionModel().selectedItemProperty().addListener(
                (observable, consultaAnterior, consultaSeleccionada) -> {
                    if (consultaSeleccionada != null) {
                        mostrarDetalleConsulta(consultaSeleccionada);
                    }
                });
    }

    // Carga los pacientes del usuario 
    private void cargarPacientes() {
        listaPacientes = FXCollections.observableArrayList(pacienteDAO.obtenerTodos());
        tablaPacientes.setItems(listaPacientes);
    }

    @FXML
    // Filtra el listado por nombre o datos visibles
    private void filtrarPacientes() {
        String texto = txtBuscarPaciente.getText().toLowerCase().trim();

        if (texto.isEmpty()) {
            tablaPacientes.setItems(listaPacientes);
            return;
        }

        ObservableList<Paciente> pacientesFiltrados = FXCollections.observableArrayList();

        for (Paciente paciente : listaPacientes) {
            String nombreCompleto = paciente.getNombreCompleto().toLowerCase();

            if (nombreCompleto.contains(texto)) {
                pacientesFiltrados.add(paciente);
            }
        }

        tablaPacientes.setItems(pacientesFiltrados);
    }

    // Esto muestra en la ficha los datos del paciente seleccionado
    private void mostrarPaciente(Paciente paciente) {
        labelNombrePaciente.setText(texto(paciente.getNombre()) + " " + texto(paciente.getApellidos()));
        labelTelefono.setText("Teléfono: " + texto(paciente.getTelefono()));
        labelCorreo.setText("Correo: " + texto(paciente.getCorreo()));
        labelDni.setText("DNI: " + texto(paciente.getDni()));
        labelFechaNacimientoResumen.setText("Fecha nacimiento: " + texto(paciente.getFechaNacimiento()));
        labelEstadoCivil.setText("Estado civil: " + texto(paciente.getEstadoCivil()));
        labelNacionalidad.setText("Nacionalidad: " + texto(paciente.getNacionalidad()));
        labelDireccion.setText("Dirección: " + texto(paciente.getDireccion()));
        labelCodigoPostal.setText("Código postal: " + texto(paciente.getCodigoPostal()));
        labelTalla.setText("Talla: " + numero(paciente.getTalla()));
        labelMasaGrasa.setText("Masa grasa: " + numero(paciente.getMasaGrasa()));
        labelMasaMagra.setText("Masa magra: " + numero(paciente.getMasaMagra()));
        labelPeso.setText("Peso: " + numero(paciente.getPesoInicial()));
        labelImc.setText("IMC: " + numero(paciente.getImcInicial()));
        labelObjetivoPrincipal.setText("Objetivo principal: control nutricional");
        labelImcIdealResumen.setText("IMC ideal: " + numero(paciente.getImcIdeal()));
        labelPesoObjetivo.setText("Peso objetivo: " + numero(paciente.getPesoIdeal()));
        mostrarHistorialClinico(paciente);

        cargarMediciones(paciente);
        cargarDatosAnaliticos(paciente);
        cargarConsultas(paciente);
        cargarAlimentosPaciente(paciente);
        cargarPlanDietetico(paciente);
        cargarGraficoProgreso(paciente);
        labelIniciales.setText(calcularIniciales(paciente));
    }

    private void configurarGraficoProgreso() {
        graficoPesoProgreso.setTitle("Evolucion del peso");
        graficoPesoProgreso.setAnimated(false);

        ejeSemanaProgreso.setLabel("Semana (0 inicial)");

        ejePesoProgreso.setAutoRanging(false);
        ejePesoProgreso.setLowerBound(0);
        ejePesoProgreso.setUpperBound(120);
        ejePesoProgreso.setTickUnit(20);
        ejePesoProgreso.setMinorTickCount(1);
    }

    //  grafico de barras enseña  la evolucion de peso del paciente
    private void cargarGraficoProgreso(Paciente paciente) {
        List<Medicion> mediciones = new ArrayList<>(medicionDAO.obtenerPorPaciente(paciente.getId()));
        agregarMedicionInicialSiFalta(mediciones, paciente);
        mediciones.sort(Comparator.comparingInt(Medicion::getSemana));

        XYChart.Series<String, Number> seriePeso = new XYChart.Series<>();
        seriePeso.setName("Peso");
        ObservableList<String> semanas = FXCollections.observableArrayList();

        double pesoMinimo = 0;
        double pesoMaximo = 0;
        boolean hayDatos = false;

        for (Medicion medicion : mediciones) {
            if (medicion.getPeso() > 0) {
                String semana = String.valueOf(medicion.getSemana());
                seriePeso.getData().add(new XYChart.Data<>(semana, medicion.getPeso()));

                if (!semanas.contains(semana)) {
                    semanas.add(semana);
                }

                if (!hayDatos) {
                    pesoMinimo = medicion.getPeso();
                    pesoMaximo = medicion.getPeso();
                } else {
                    if (medicion.getPeso() < pesoMinimo) {
                        pesoMinimo = medicion.getPeso();
                    }

                    if (medicion.getPeso() > pesoMaximo) {
                        pesoMaximo = medicion.getPeso();
                    }
                }

                hayDatos = true;
            }
        }

        graficoPesoProgreso.getData().clear();

        if (!hayDatos) {
            labelProgresoEstado.setText("No hay pesos registrados para este paciente.");
            ejeSemanaProgreso.setCategories(FXCollections.observableArrayList("0", "1"));
            ejePesoProgreso.setLowerBound(0);
            ejePesoProgreso.setUpperBound(120);
            return;
        }

        ejeSemanaProgreso.setCategories(semanas);
        ajustarEjesProgreso(pesoMinimo, pesoMaximo);
        graficoPesoProgreso.getData().add(seriePeso);
        labelProgresoEstado.setText("Peso registrado desde la ficha inicial y las consultas.");
    }

    private void agregarMedicionInicialSiFalta(List<Medicion> mediciones, Paciente paciente) {
        boolean tieneInicial = false;

        for (Medicion medicion : mediciones) {
            if (medicion.getSemana() == 0) {
                tieneInicial = true;
            }
        }

        if (!tieneInicial && paciente.getPesoInicial() > 0) {
            mediciones.add(crearMedicionInicial(paciente));
        }
    }

    private void ajustarEjesProgreso(double pesoMinimo, double pesoMaximo) {
        double limiteInferior = Math.floor((pesoMinimo - 10) / 20) * 20;
        double limiteSuperior = Math.ceil((pesoMaximo + 10) / 20) * 20;

        if (limiteInferior < 0) {
            limiteInferior = 0;
        }

        if (limiteSuperior <= limiteInferior) {
            limiteSuperior = limiteInferior + 20;
        }

        ejePesoProgreso.setLowerBound(limiteInferior);
        ejePesoProgreso.setUpperBound(limiteSuperior);
        ejePesoProgreso.setTickUnit(20);
    }

    // Carga el historial de consultas 
    private void cargarConsultas(Paciente paciente) {
        ObservableList<Consulta> consultas = FXCollections.observableArrayList(
                consultaDAO.obtenerPorPaciente(paciente.getId()));

        tablaConsultasRecientes.setItems(consultas);
        tablaConsultas.setItems(consultas);

        if (consultas.isEmpty()) {
            labelFechaConsulta.setText("Fecha: -");
            labelMotivoConsulta.setText("Motivo: -");
            limpiarDetalleConsulta();
            return;
        }

        Consulta ultimaConsulta = consultas.get(0);
        labelFechaConsulta.setText("Fecha: " + texto(ultimaConsulta.getFecha()));
        labelMotivoConsulta.setText("Motivo: " + texto(ultimaConsulta.getMotivo()));
        labelPeso.setText("Peso: " + ultimaConsulta.getPesoTexto());
        mostrarDetalleConsulta(ultimaConsulta);
    }

    private void mostrarHistorialClinico(Paciente paciente) {
        labelHistorialPatologias.setText("Patologías: " + texto(paciente.getPatologias()));
        labelHistorialMedicacion.setText("Medicación: " + texto(paciente.getMedicacion()));
        labelHistorialAntecedentes.setText("Antecedentes familiares: " + texto(paciente.getAntecedentesFamiliares()));
        labelHistorialFumador.setText("Fumador: " + texto(paciente.getFumador()));
        labelHistorialFrecuenciaFumador.setText("Frecuencia: " + texto(paciente.getFrecuenciaFumador()));
        labelHistorialAlergias.setText("Alergias e intolerancias: " + texto(paciente.getAlergiasIntolerancias()));
    }

    private void cargarAlimentosPaciente(Paciente paciente) {
        ObservableList<Alimento> alimentos = FXCollections.observableArrayList(
                pacienteAlimentoDAO.obtenerPorPaciente(paciente.getId()));

        tablaAlimentosPaciente.setItems(alimentos);
        actualizarGraficoAlimentos(alimentos);
    }

    // Carga el historial de planes dieteticos del paciente
    private void cargarPlanDietetico(Paciente paciente) {
        ObservableList<PlanDietetico> plan = FXCollections.observableArrayList(
                planDieteticoDAO.obtenerHistorialPorPaciente(paciente.getId()));

        tablaPlanDietetico.setItems(plan);
    }

    // Gráfico de alimentos
    private void actualizarGraficoAlimentos(ObservableList<Alimento> alimentos) {
        double totalProteina = 0;
        double totalHidratos = 0;
        double totalGrasa = 0;
        double totalFibra = 0;

        for (Alimento alimento : alimentos) {
            totalProteina += alimento.getProteina();
            totalHidratos += alimento.getHidratosCarbono();
            totalGrasa += alimento.getGrasa();
            totalFibra += alimento.getFibra();
        }

        ObservableList<PieChart.Data> datosGrafico = FXCollections.observableArrayList();
        double totalMacros = totalProteina + totalHidratos + totalGrasa + totalFibra;

        if (totalMacros > 0 && totalProteina > 0) {
            datosGrafico.add(new PieChart.Data(etiquetaPorcentaje("Proteínas", totalProteina, totalMacros), totalProteina));
        }

        if (totalMacros > 0 && totalHidratos > 0) {
            datosGrafico.add(new PieChart.Data(etiquetaPorcentaje("H. carbono", totalHidratos, totalMacros), totalHidratos));
        }

        if (totalMacros > 0 && totalGrasa > 0) {
            datosGrafico.add(new PieChart.Data(etiquetaPorcentaje("Grasa", totalGrasa, totalMacros), totalGrasa));
        }

        if (totalMacros > 0 && totalFibra > 0) {
            datosGrafico.add(new PieChart.Data(etiquetaPorcentaje("Fibra", totalFibra, totalMacros), totalFibra));
        }

        if (datosGrafico.isEmpty()) {
            datosGrafico.add(new PieChart.Data("Sin datos", 1));
        }

        graficoAlimentosPaciente.setData(datosGrafico);
    }

    private String etiquetaPorcentaje(String nombre, double valor, double total) {
        double porcentaje = (valor * 100) / total;
        return nombre + " " + String.format("%.1f%%", porcentaje);
    }

    // Muestra el detalle de una consulta seleccionada
    private void mostrarDetalleConsulta(Consulta consulta) {
        labelConsultaDesayuno.setText("Desayuno: " + texto(consulta.getDesayuno()));
        labelConsultaMediaManana.setText("Media mañana: " + texto(consulta.getMediaManana()));
        labelConsultaComida.setText("Comida: " + texto(consulta.getComida()));
        labelConsultaMerienda.setText("Merienda: " + texto(consulta.getMerienda()));
        labelConsultaCena.setText("Cena: " + texto(consulta.getCena()));
        labelConsultaSnacks.setText("Picoteos: " + texto(consulta.getSnacks()));
        labelConsultaAgua.setText("Agua: " + texto(consulta.getAgua()));
        labelConsultaActividad.setText("Actividad física: " + texto(consulta.getActividadFisica()));
        labelConsultaHambre.setText("Hambre/ansiedad: " + texto(consulta.getHambreAnsiedad()));
        labelConsultaDigestion.setText("Digestión: " + texto(consulta.getDigestion()));
        labelConsultaSueno.setText("Sueño: " + texto(consulta.getSueno()));
        labelConsultaAdherencia.setText("Adherencia: " + texto(consulta.getAdherencia()));
    }

    private void limpiarDetalleConsulta() {
        labelConsultaDesayuno.setText("Desayuno: -");
        labelConsultaMediaManana.setText("Media mañana: -");
        labelConsultaComida.setText("Comida: -");
        labelConsultaMerienda.setText("Merienda: -");
        labelConsultaCena.setText("Cena: -");
        labelConsultaSnacks.setText("Picoteos: -");
        labelConsultaAgua.setText("Agua: -");
        labelConsultaActividad.setText("Actividad física: -");
        labelConsultaHambre.setText("Hambre/ansiedad: -");
        labelConsultaDigestion.setText("Digestión: -");
        labelConsultaSueno.setText("Sueño: -");
        labelConsultaAdherencia.setText("Adherencia: -");
    }

    // Carga los ultimos datos analiticos guardados
    private void cargarDatosAnaliticos(Paciente paciente) {
        DatoAnalitico dato = datoAnaliticoDAO.obtenerUltimoPorPaciente(paciente.getId());

        if (dato == null) {
            labelTensionArterialResumen.setText("Tensión arterial: -");
            return;
        }

        labelTensionArterialResumen.setText("Tensión arterial: " + texto(dato.getTensionArterial()));
    }

    // Carga las mediciones y los valores corporales del paciente
    private void cargarMediciones(Paciente paciente) {
        ObservableList<Medicion> mediciones = FXCollections.observableArrayList(
                medicionDAO.obtenerPorPaciente(paciente.getId()));

        if (mediciones.isEmpty()) {
            mediciones.add(crearMedicionInicial(paciente));
            tablaMediciones.setItems(mediciones);
            mostrarMedicionesIniciales(paciente);
            return;
        }

        tablaMediciones.setItems(mediciones);
        Medicion ultimaMedicion = mediciones.get(0);
        Medicion medicionInicial = buscarMedicionInicial(mediciones);

        labelPesoMediciones.setText("Peso: " + numero(valorConRespaldo(ultimaMedicion.getPeso(), paciente.getPesoInicial())));
        labelTallaMediciones.setText("Talla: " + numero(paciente.getTalla()));
        labelImcMediciones.setText("IMC: " + numero(valorConRespaldo(ultimaMedicion.getImc(), paciente.getImcInicial())));
        labelMasaGrasaMediciones.setText("Masa grasa: " + numero(valorConRespaldo(ultimaMedicion.getMasaGrasa(), paciente.getMasaGrasa())));
        labelMasaMagraMediciones.setText("Masa magra: " + numero(valorConRespaldo(ultimaMedicion.getMasaMagra(), paciente.getMasaMagra())));
        labelCinturaMediciones.setText("Circunferencia cintura: " + numero(valorConRespaldo(ultimaMedicion.getCircunferenciaCintura(), medicionInicial.getCircunferenciaCintura())));
        labelCaderaMediciones.setText("Circunferencia cadera: " + numero(valorConRespaldo(ultimaMedicion.getCircunferenciaCadera(), medicionInicial.getCircunferenciaCadera())));
        labelMusloMediciones.setText("Circunferencia muslo: " + numero(valorConRespaldo(ultimaMedicion.getCircunferenciaMuslo(), medicionInicial.getCircunferenciaMuslo())));
        labelPiernaMediciones.setText("Circunferencia pierna: " + numero(valorConRespaldo(ultimaMedicion.getCircunferenciaPierna(), medicionInicial.getCircunferenciaPierna())));
        labelPliegueBicepsMediciones.setText("Pliegue bíceps: " + numero(valorConRespaldo(ultimaMedicion.getPliegueBiceps(), medicionInicial.getPliegueBiceps())));
        labelPliegueTricepsMediciones.setText("Pliegue tríceps: " + numero(valorConRespaldo(ultimaMedicion.getPliegueTriceps(), medicionInicial.getPliegueTriceps())));
        labelPliegueSubescapularMediciones.setText("Pliegue subescapular: " + numero(valorConRespaldo(ultimaMedicion.getPliegueSubescapular(), medicionInicial.getPliegueSubescapular())));
        labelPliegueSuprailiacoMediciones.setText("Pliegue suprailíaco: " + numero(valorConRespaldo(ultimaMedicion.getPliegueSuprailiaco(), medicionInicial.getPliegueSuprailiaco())));
        labelKcalObjetivoResumen.setText("Kcal recomendadas: " + numero(valorConRespaldo(ultimaMedicion.getKcalConsumir(), medicionInicial.getKcalConsumir())));
    }

    private Medicion buscarMedicionInicial(ObservableList<Medicion> mediciones) {
        for (Medicion medicion : mediciones) {
            if (medicion.getSemana() == 0) {
                return medicion;
            }
        }

        return new Medicion();
    }

    private double valorConRespaldo(double valorPrincipal, double valorRespaldo) {
        if (valorPrincipal != 0) {
            return valorPrincipal;
        } else {
            return valorRespaldo;
        }
    }

    private Medicion crearMedicionInicial(Paciente paciente) {
        Medicion medicion = new Medicion();

        medicion.setPacienteId(paciente.getId());
        medicion.setFecha("Inicial");
        medicion.setSemana(0);
        medicion.setPeso(paciente.getPesoInicial());
        medicion.setImc(paciente.getImcInicial());
        medicion.setMasaGrasa(paciente.getMasaGrasa());
        medicion.setMasaMagra(paciente.getMasaMagra());

        return medicion;
    }

    private void mostrarMedicionesIniciales(Paciente paciente) {
        labelPesoMediciones.setText("Peso inicial: " + numero(paciente.getPesoInicial()));
        labelTallaMediciones.setText("Talla: " + numero(paciente.getTalla()));
        labelImcMediciones.setText("IMC inicial: " + numero(paciente.getImcInicial()));
        labelMasaGrasaMediciones.setText("Masa grasa: " + numero(paciente.getMasaGrasa()));
        labelMasaMagraMediciones.setText("Masa magra: " + numero(paciente.getMasaMagra()));
        labelCinturaMediciones.setText("Circunferencia cintura: -");
        labelCaderaMediciones.setText("Circunferencia cadera: -");
        labelMusloMediciones.setText("Circunferencia muslo: -");
        labelPiernaMediciones.setText("Circunferencia pierna: -");
        labelPliegueBicepsMediciones.setText("Pliegue bíceps: -");
        labelPliegueTricepsMediciones.setText("Pliegue tríceps: -");
        labelPliegueSubescapularMediciones.setText("Pliegue subescapular: -");
        labelPliegueSuprailiacoMediciones.setText("Pliegue suprailíaco: -");
        labelKcalObjetivoResumen.setText("Kcal recomendadas: -");
    }

    @FXML
    private void verPerfilCompleto() {
        Paciente pacienteSeleccionado = tablaPacientes.getSelectionModel().getSelectedItem();

        if (pacienteSeleccionado == null) {
            logger.warning("Debes seleccionar un paciente");
            return;
        }

        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/vista/ficha_paciente.fxml"));
            Scene escenaActual = txtBuscarPaciente.getScene();
            Stage ventana = (Stage) escenaActual.getWindow();

            Scene escena = new Scene(cargador.load(), escenaActual.getWidth(), escenaActual.getHeight());
            ConfiguracionApp.aplicar(escena);
            FichaPacienteControlador controlador = cargador.getController();
            controlador.recibirPaciente(pacienteSeleccionado);
            controlador.modoSoloLectura();

            ventana.setScene(escena);
            ventana.setMaximized(true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void ocultarPaneles() {
        panelResumen.setVisible(false);
        panelResumen.setManaged(false);
        panelMediciones.setVisible(false);
        panelMediciones.setManaged(false);
        panelConsultas.setVisible(false);
        panelConsultas.setManaged(false);
        panelHistorial.setVisible(false);
        panelHistorial.setManaged(false);
        panelPlan.setVisible(false);
        panelPlan.setManaged(false);
        panelPlanDietetico.setVisible(false);
        panelPlanDietetico.setManaged(false);
        panelProgreso.setVisible(false);
        panelProgreso.setManaged(false);
        panelDocumentos.setVisible(false);
        panelDocumentos.setManaged(false);
    }

    private void marcarTabActiva(Button botonActivo) {
        btnResumen.setStyle(estiloTabInactiva);
        btnMediciones.setStyle(estiloTabInactiva);
        btnConsultas.setStyle(estiloTabInactiva);
        btnHistorial.setStyle(estiloTabInactiva);
        btnPlan.setStyle(estiloTabInactiva);
        btnPlanDietetico.setStyle(estiloTabInactiva);
        btnProgreso.setStyle(estiloTabInactiva);
        btnDocumentos.setStyle(estiloTabInactiva);
        botonActivo.setStyle(estiloTabActiva);
    }

    @FXML
    private void mostrarResumen() {
        ocultarPaneles();
        panelResumen.setVisible(true);
        panelResumen.setManaged(true);
        marcarTabActiva(btnResumen);
    }

    @FXML
    private void mostrarMediciones() {
        ocultarPaneles();
        panelMediciones.setVisible(true);
        panelMediciones.setManaged(true);
        marcarTabActiva(btnMediciones);
    }

    @FXML
    private void mostrarConsultas() {
        mostrarPanelPendiente(panelConsultas, btnConsultas);
    }

    @FXML
    private void mostrarHistorial() {
        mostrarPanelPendiente(panelHistorial, btnHistorial);
    }

    @FXML
    private void mostrarPlan() {
        mostrarPanelPendiente(panelPlan, btnPlan);
    }

    @FXML
    private void mostrarPlanDietetico() {
        mostrarPanelPendiente(panelPlanDietetico, btnPlanDietetico);
        Paciente pacienteSeleccionado = tablaPacientes.getSelectionModel().getSelectedItem();

        if (pacienteSeleccionado != null) {
            cargarPlanDietetico(pacienteSeleccionado);
        }
    }

    @FXML
    private void mostrarProgreso() {
        mostrarPanelPendiente(panelProgreso, btnProgreso);
        Paciente pacienteSeleccionado = tablaPacientes.getSelectionModel().getSelectedItem();

        if (pacienteSeleccionado != null) {
            cargarGraficoProgreso(pacienteSeleccionado);
        }
    }

    @FXML
    private void mostrarDocumentos() {
        mostrarPanelPendiente(panelDocumentos, btnDocumentos);
    }

    @FXML
    // Genera el PDF del paciente seleccionado
    private void generarDocumentacion() {
        Paciente pacienteSeleccionado = tablaPacientes.getSelectionModel().getSelectedItem();

        if (pacienteSeleccionado == null) {
            mostrarAviso("Selecciona un paciente", "Elige un paciente antes de generar la documentacion.");
            return;
        }

        FileChooser selectorArchivo = new FileChooser();
        selectorArchivo.setTitle("Guardar documentacion del paciente");
        selectorArchivo.setInitialFileName(nombreArchivoPaciente(pacienteSeleccionado) + "-documentacion.pdf");
        selectorArchivo.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Documento PDF", "*.pdf"));

        Stage ventana = (Stage) txtBuscarPaciente.getScene().getWindow();
        File destino = selectorArchivo.showSaveDialog(ventana);

        if (destino == null) {
            return;
        }

        try {
            List<Consulta> consultas = consultaDAO.obtenerPorPaciente(pacienteSeleccionado.getId());
            DocumentacionPacientePdf.generar(destino.toPath(), pacienteSeleccionado, consultas);
            mostrarAviso("Documentacion generada", "El PDF se ha guardado correctamente.");
        } catch (IOException e) {
            mostrarAviso("Error al generar PDF", "No se pudo crear la documentacion del paciente.");
            e.printStackTrace();
        }
    }

    @FXML
    // Genera el documento editable del paciente seleccionado
    private void generarDocumentacionEditable() {
        Paciente pacienteSeleccionado = tablaPacientes.getSelectionModel().getSelectedItem();

        if (pacienteSeleccionado == null) {
            mostrarAviso("Selecciona un paciente", "Elige un paciente antes de generar la documentacion editable.");
            return;
        }

        FileChooser selectorArchivo = new FileChooser();
        selectorArchivo.setTitle("Guardar documentacion editable del paciente");
        selectorArchivo.setInitialFileName(nombreArchivoPaciente(pacienteSeleccionado) + "-documentacion-editable.odt");
        selectorArchivo.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Documento editable ODT", "*.odt"));

        Stage ventana = (Stage) txtBuscarPaciente.getScene().getWindow();
        File destino = selectorArchivo.showSaveDialog(ventana);

        if (destino == null) {
            return;
        }

        try {
            List<Consulta> consultas = consultaDAO.obtenerPorPaciente(pacienteSeleccionado.getId());
            DocumentacionPacienteEditable.generar(destino.toPath(), pacienteSeleccionado, consultas);
            mostrarAviso("Documentacion generada", "El documento editable se ha guardado correctamente.");
        } catch (IOException e) {
            mostrarAviso("Error al generar documento", "No se pudo crear la documentacion editable del paciente.");
            e.printStackTrace();
        }
    }

    private void mostrarPanelPendiente(VBox panel, Button boton) {
        ocultarPaneles();
        panel.setVisible(true);
        panel.setManaged(true);
        marcarTabActiva(boton);
    }

    @FXML
    // Abre una consulta nueva para el paciente seleccionado
    private void nuevaConsulta() {
        Paciente pacienteSeleccionado = tablaPacientes.getSelectionModel().getSelectedItem();

        if (pacienteSeleccionado == null) {
            logger.warning("Debes seleccionar un paciente");
            return;
        }

        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/vista/consulta.fxml"));
            Scene escenaActual = txtBuscarPaciente.getScene();
            Stage ventana = (Stage) escenaActual.getWindow();

            Scene escena = new Scene(cargador.load(), escenaActual.getWidth(), escenaActual.getHeight());
            ConfiguracionApp.aplicar(escena);
            ConsultaControlador controlador = cargador.getController();
            controlador.recibirPaciente(pacienteSeleccionado);

            ventana.setScene(escena);
            ventana.setMaximized(true);

        } catch (Exception e) {
            e.printStackTrace();
        }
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
    private void nuevoPaciente() {
        cambiarEscena("/vista/ficha_paciente.fxml");
    }

    @FXML
    // Elimina el paciente seleccionado tras confirmar
    private void eliminarPaciente() {
        Paciente pacienteSeleccionado = tablaPacientes.getSelectionModel().getSelectedItem();

        if (pacienteSeleccionado == null) {
            logger.warning("Selecciona un paciente");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Eliminar paciente");
        alerta.setHeaderText("¿Seguro que quieres eliminar el paciente?");
        alerta.setContentText(pacienteSeleccionado.getNombreCompleto());

        ButtonType resultado = alerta.showAndWait().orElse(ButtonType.CANCEL);

        if (resultado == ButtonType.OK && pacienteDAO.eliminar(pacienteSeleccionado.getId())) {
            cargarPacientes();
            limpiarDetallePaciente();
            logger.info("Paciente eliminado");
        }
    }

    @FXML
    // Abre la ficha completa para editar el paciente
    private void editarPaciente() {
        Paciente pacienteSeleccionado = tablaPacientes.getSelectionModel().getSelectedItem();

        if (pacienteSeleccionado == null) {
            logger.warning("Debes seleccionar un paciente");
            return;
        }

        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/vista/ficha_paciente.fxml"));
            Scene escenaActual = txtBuscarPaciente.getScene();
            Stage ventana = (Stage) escenaActual.getWindow();

            Scene escena = new Scene(cargador.load(), escenaActual.getWidth(), escenaActual.getHeight());
            ConfiguracionApp.aplicar(escena);
            FichaPacienteControlador controlador = cargador.getController();
            controlador.recibirPaciente(pacienteSeleccionado);

            ventana.setScene(escena);
            ventana.setMaximized(true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void cerrarSesion() {
        cambiarEscena("/vista/login.fxml");
    }

    @FXML
    private void irConfiguracion() {
        cambiarEscena("/vista/configuracion.fxml");
    }

    // Cambia a otra pantalla manteniendo la configuracion
    private void cambiarEscena(String rutaFxml) {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource(rutaFxml));
            Stage ventana = (Stage) txtBuscarPaciente.getScene().getWindow();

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

    private void limpiarDetallePaciente() {
        labelNombrePaciente.setText("Selecciona un paciente");
        labelIniciales.setText("NA");
        labelTelefono.setText("Teléfono: -");
        labelCorreo.setText("Correo: -");
        labelDni.setText("DNI: -");
        labelFechaNacimientoResumen.setText("Fecha nacimiento: -");
        labelEstadoCivil.setText("Estado civil: -");
        labelNacionalidad.setText("Nacionalidad: -");
        labelDireccion.setText("Dirección: -");
        labelCodigoPostal.setText("Código postal: -");
        labelTensionArterialResumen.setText("Tensión arterial: -");
        labelTalla.setText("Talla: -");
        labelMasaGrasa.setText("Masa grasa: -");
        labelMasaMagra.setText("Masa magra: -");
        labelPeso.setText("Peso: -");
        labelImc.setText("IMC: -");
        labelFechaConsulta.setText("Fecha: -");
        labelMotivoConsulta.setText("Motivo: -");
        labelObjetivoPrincipal.setText("Objetivo principal: -");
        labelImcIdealResumen.setText("IMC ideal: -");
        labelPesoObjetivo.setText("Peso objetivo: -");
        labelKcalObjetivoResumen.setText("Kcal recomendadas: -");
        tablaMediciones.setItems(FXCollections.observableArrayList());
        tablaConsultasRecientes.setItems(FXCollections.observableArrayList());
        tablaConsultas.setItems(FXCollections.observableArrayList());
        tablaAlimentosPaciente.setItems(FXCollections.observableArrayList());
        tablaPlanDietetico.setItems(FXCollections.observableArrayList());
        graficoAlimentosPaciente.setData(FXCollections.observableArrayList(new PieChart.Data("Sin datos", 1)));
        graficoPesoProgreso.getData().clear();
        labelProgresoEstado.setText("Selecciona un paciente para ver la evolucion del peso.");
        limpiarDetalleConsulta();
        limpiarDetalleMediciones();
        limpiarHistorialClinico();
    }

    private void limpiarHistorialClinico() {
        labelHistorialPatologias.setText("Patologías: -");
        labelHistorialMedicacion.setText("Medicación: -");
        labelHistorialAntecedentes.setText("Antecedentes familiares: -");
        labelHistorialFumador.setText("Fumador: -");
        labelHistorialFrecuenciaFumador.setText("Frecuencia: -");
        labelHistorialAlergias.setText("Alergias e intolerancias: -");
    }

    private void limpiarDetalleMediciones() {
        labelPesoMediciones.setText("Peso inicial: -");
        labelTallaMediciones.setText("Talla: -");
        labelImcMediciones.setText("IMC inicial: -");
        labelMasaGrasaMediciones.setText("Masa grasa: -");
        labelMasaMagraMediciones.setText("Masa magra: -");
        labelCinturaMediciones.setText("Circunferencia cintura: -");
        labelCaderaMediciones.setText("Circunferencia cadera: -");
        labelMusloMediciones.setText("Circunferencia muslo: -");
        labelPiernaMediciones.setText("Circunferencia pierna: -");
        labelPliegueBicepsMediciones.setText("Pliegue bíceps: -");
        labelPliegueTricepsMediciones.setText("Pliegue tríceps: -");
        labelPliegueSubescapularMediciones.setText("Pliegue subescapular: -");
        labelPliegueSuprailiacoMediciones.setText("Pliegue suprailíaco: -");
    }

    private String calcularIniciales(Paciente paciente) {
        String iniciales = "";

        if (paciente.getNombre() != null && !paciente.getNombre().isBlank()) {
            iniciales += paciente.getNombre().charAt(0);
        }

        if (paciente.getApellidos() != null && !paciente.getApellidos().isBlank()) {
            iniciales += paciente.getApellidos().charAt(0);
        }

        if (iniciales.isBlank()) {
            return "NA";
        } else {
            return iniciales.toUpperCase();
        }
    }

    private String texto(String valor) {
        if (valor == null || valor.isBlank()) {
            return "-";
        } else {
            return valor;
        }
    }

    private String nombreArchivoPaciente(Paciente paciente) {
        String nombre = paciente.getNombreCompleto().toLowerCase().trim();
        nombre = nombre.replace(" ", "-");
        nombre = nombre.replaceAll("[^a-z0-9-]", "");

        if (nombre.isBlank()) {
            return "paciente";
        }

        return nombre;
    }

    private void mostrarAviso(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private String numero(double valor) {
        if (valor == 0) {
            return "-";
        } else {
            return String.format("%.2f", valor);
        }
    }
}
