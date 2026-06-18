package com.nutriallin.controlador;

import com.nutriallin.dao.PacienteDAO;
import com.nutriallin.dao.MedicionDAO;
import com.nutriallin.dao.DatoAnaliticoDAO;
import com.nutriallin.modelo.DatoAnalitico;
import com.nutriallin.modelo.Medicion;
import com.nutriallin.modelo.Paciente;
import com.nutriallin.util.ConfiguracionApp;
import com.nutriallin.util.SesionUsuario;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import java.util.logging.Logger;
import javafx.stage.Stage;

// Controla el formulario completo de datos del paciente
public class FichaPacienteControlador {

    private static final Logger logger = Logger.getLogger(FichaPacienteControlador.class.getName());

    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtApellidos;
    @FXML
    private TextField txtFechaNacimiento;
    @FXML
    private TextField txtDni;
    @FXML
    private TextField txtEstadoCivil;
    @FXML
    private TextField txtNacionalidad;
    @FXML
    private TextField txtCodigoPostal;
    @FXML
    private TextField txtDireccion;
    @FXML
    private TextField txtTelefono;
    @FXML
    private TextField txtCorreo;

    @FXML
    private TextField txtFechaMedicion;
    @FXML
    private TextField txtSemana;
    @FXML
    private TextField txtPesoInicial;
    @FXML
    private TextField txtTalla;
    @FXML
    private TextField txtImcInicial;
    @FXML
    private TextField txtMasaMagra;
    @FXML
    private TextField txtMasaGrasa;
    @FXML
    private TextField txtCircunferenciaCintura;
    @FXML
    private TextField txtCircunferenciaCadera;
    @FXML
    private TextField txtCircunferenciaMuslo;
    @FXML
    private TextField txtCircunferenciaPierna;
    @FXML
    private TextField txtPliegueBiceps;
    @FXML
    private TextField txtPliegueTriceps;
    @FXML
    private TextField txtPliegueSubescapular;
    @FXML
    private TextField txtPliegueSuprailiaco;

    @FXML
    private Label labelImcIdeal;
    @FXML
    private Label labelPesoIdeal;
    @FXML
    private Label labelKcalObjetivo;
    @FXML
    private ComboBox<String> comboActividadFisica;
    @FXML
    private TextField txtTensionArterial;
    @FXML
    private TextField txtPatologias;
    @FXML
    private TextField txtMedicacion;
    @FXML
    private TextField txtAntecedentesFamiliares;
    @FXML
    private ComboBox<String> comboFumador;
    @FXML
    private TextField txtFrecuenciaFumador;
    @FXML
    private TextField txtAlergiasIntolerancias;
    @FXML
    private TextField txtConsumoTernera;
    @FXML
    private ComboBox<String> comboConsumoTernera;
    @FXML
    private TextField txtConsumoPescado;
    @FXML
    private ComboBox<String> comboConsumoPescado;
    @FXML
    private TextField txtConsumoPollo;
    @FXML
    private ComboBox<String> comboConsumoPollo;
    @FXML
    private TextField txtConsumoCerdo;
    @FXML
    private ComboBox<String> comboConsumoCerdo;
    @FXML
    private TextField txtConsumoHuevo;
    @FXML
    private ComboBox<String> comboConsumoHuevo;
    @FXML
    private TextField txtConsumoArroz;
    @FXML
    private ComboBox<String> comboConsumoArroz;
    @FXML
    private TextField txtConsumoPatatas;
    @FXML
    private ComboBox<String> comboConsumoPatatas;
    @FXML
    private TextField txtConsumoVerduras;
    @FXML
    private ComboBox<String> comboConsumoVerduras;
    @FXML
    private TextField txtConsumoLegumbres;
    @FXML
    private ComboBox<String> comboConsumoLegumbres;
    @FXML
    private TextField txtConsumoLacteos;
    @FXML
    private ComboBox<String> comboConsumoLacteos;
    @FXML
    private TextField txtConsumoFrutosSecos;
    @FXML
    private ComboBox<String> comboConsumoFrutosSecos;
    @FXML
    private TextField txtConsumoEmbutidos;
    @FXML
    private ComboBox<String> comboConsumoEmbutidos;
    @FXML
    private TextField txtConsumoFrutas;
    @FXML
    private ComboBox<String> comboConsumoFrutas;

    private Paciente pacienteTemporal;
    private final MedicionDAO medicionDAO = new MedicionDAO();
    private final DatoAnaliticoDAO datoAnaliticoDAO = new DatoAnaliticoDAO();

    @FXML
    // Prepara los campos y calculos automaticos de la ficha
    private void initialize() {
        comboFumador.setItems(FXCollections.observableArrayList("No", "Sí"));
        comboFumador.setValue("No");
        comboActividadFisica.setItems(FXCollections.observableArrayList(
                "Sedentaria", "Ligera", "Moderada", "Alta", "Muy alta"));
        comboActividadFisica.setValue("Sedentaria");
        configurarCombosFrecuenciaConsumo();
        actualizarCampoFrecuenciaFumador();

        comboFumador.valueProperty().addListener((observable, valorAnterior, valorNuevo) -> {
            actualizarCampoFrecuenciaFumador();
        });

        txtFechaNacimiento.textProperty().addListener((observable, valorAnterior, valorNuevo) -> {
            actualizarCalculosAutomaticos();
        });

        txtPesoInicial.textProperty().addListener((observable, valorAnterior, valorNuevo) -> {
            actualizarCalculosAutomaticos();
        });

        txtTalla.textProperty().addListener((observable, valorAnterior, valorNuevo) -> {
            actualizarCalculosAutomaticos();
        });

        comboActividadFisica.valueProperty().addListener((observable, valorAnterior, valorNuevo) -> {
            actualizarCalculosAutomaticos();
        });
    }

    // Carga un paciente existente para editarlo o consultarlo
    public void recibirPaciente(Paciente paciente) {
        this.pacienteTemporal = paciente;

        if (paciente != null) {
            txtNombre.setText(paciente.getNombre());
            txtApellidos.setText(paciente.getApellidos());
            txtFechaNacimiento.setText(paciente.getFechaNacimiento());
            txtDni.setText(paciente.getDni());
            txtEstadoCivil.setText(paciente.getEstadoCivil());
            txtNacionalidad.setText(paciente.getNacionalidad());
            txtDireccion.setText(paciente.getDireccion());
            txtCodigoPostal.setText(paciente.getCodigoPostal());
            txtTelefono.setText(paciente.getTelefono());
            txtCorreo.setText(paciente.getCorreo());
            txtTalla.setText(String.valueOf(paciente.getTalla()));
            txtPesoInicial.setText(String.valueOf(paciente.getPesoInicial()));
            txtImcInicial.setText(String.valueOf(paciente.getImcInicial()));
            txtMasaMagra.setText(String.valueOf(paciente.getMasaMagra()));
            txtMasaGrasa.setText(String.valueOf(paciente.getMasaGrasa()));
            txtPatologias.setText(texto(paciente.getPatologias()));
            txtMedicacion.setText(texto(paciente.getMedicacion()));
            txtAntecedentesFamiliares.setText(texto(paciente.getAntecedentesFamiliares()));
            comboFumador.setValue(valorFumador(paciente.getFumador()));
            txtFrecuenciaFumador.setText(texto(paciente.getFrecuenciaFumador()));
            txtAlergiasIntolerancias.setText(texto(paciente.getAlergiasIntolerancias()));
            comboActividadFisica.setValue(valorActividadFisica(paciente.getActividadFisica()));
            cargarFrecuenciaConsumoAlimentos(paciente.getFrecuenciaConsumoAlimentos());
            actualizarCampoFrecuenciaFumador();
            labelImcIdeal.setText("IMC ideal: " + numeroTexto(paciente.getImcIdeal()));
            labelPesoIdeal.setText("Peso ideal: " + numeroTexto(paciente.getPesoIdeal()));
            cargarUltimaMedicion(paciente.getId());
            cargarDatosAnaliticos(paciente.getId());
            actualizarCalculosAutomaticos();
        }
    }

    @FXML
    // Guarda los datos personales, mediciones y analiticas del paciente
    private void guardarFichaPaciente() {
        Paciente paciente;

        if (pacienteTemporal != null) {
            paciente = pacienteTemporal;
        } else {
            paciente = new Paciente();
        }

        paciente.setUsuarioId(SesionUsuario.getUsuarioId());
        paciente.setNombre(txtNombre.getText());
        paciente.setApellidos(txtApellidos.getText());

        paciente.setFechaNacimiento(txtFechaNacimiento.getText());

        paciente.setDni(txtDni.getText());
        paciente.setEstadoCivil(txtEstadoCivil.getText());
        paciente.setNacionalidad(txtNacionalidad.getText());
        paciente.setDireccion(txtDireccion.getText());
        paciente.setCodigoPostal(txtCodigoPostal.getText());
        paciente.setTelefono(txtTelefono.getText());
        paciente.setCorreo(txtCorreo.getText());
        paciente.setPatologias(txtPatologias.getText());
        paciente.setMedicacion(txtMedicacion.getText());
        paciente.setAntecedentesFamiliares(txtAntecedentesFamiliares.getText());
        paciente.setFumador(comboFumador.getValue());

        if ("Sí".equals(comboFumador.getValue())) {
            paciente.setFrecuenciaFumador(txtFrecuenciaFumador.getText());
        } else {
            paciente.setFrecuenciaFumador("");
        }

        paciente.setAlergiasIntolerancias(txtAlergiasIntolerancias.getText());
        paciente.setActividadFisica(comboActividadFisica.getValue());
        paciente.setFrecuenciaConsumoAlimentos(crearTextoFrecuenciaConsumoAlimentos());

        double peso = convertirDouble(txtPesoInicial.getText());
        double talla = convertirDouble(txtTalla.getText());

        double imc = calcularImc(peso, talla);
        double imcIdeal = 22;
        double pesoIdeal = calcularPesoIdeal(talla);
        double kcalRecomendadas = calcularKcalRecomendadas(peso, talla, imc);

        txtImcInicial.setText(String.valueOf(imc));

        labelImcIdeal.setText("IMC ideal: " + numeroTexto(imcIdeal));
        labelPesoIdeal.setText("Peso ideal: " + numeroTexto(pesoIdeal));
        labelKcalObjetivo.setText("Kcal recomendadas: " + numeroTexto(kcalRecomendadas));

        paciente.setTalla(talla);
        paciente.setPesoInicial(peso);
        paciente.setImcInicial(imc);
        paciente.setImcIdeal(imcIdeal);
        paciente.setPesoIdeal(pesoIdeal);
        paciente.setMasaMagra(convertirDouble(txtMasaMagra.getText()));
        paciente.setMasaGrasa(convertirDouble(txtMasaGrasa.getText()));

        PacienteDAO pacienteDAO = new PacienteDAO();
        logger.info("Nombre a guardar: " + txtNombre.getText());

        boolean correcto;
        int idPaciente;

        if (pacienteTemporal != null) {
            correcto = pacienteDAO.actualizar(paciente);
            idPaciente = paciente.getId();
        } else {
            idPaciente = pacienteDAO.guardar(paciente);
            correcto = idPaciente != -1;
            paciente.setId(idPaciente);
        }

        if (correcto) {
            Medicion medicion = crearMedicionDesdeFormulario(idPaciente, imc, kcalRecomendadas);
            boolean medicionGuardada = medicionDAO.guardarOActualizarInicial(medicion);
            boolean datoAnaliticoGuardado = datoAnaliticoDAO.guardarOActualizarInicial(
                    crearDatoAnaliticoDesdeFormulario(idPaciente, medicion.getFecha()));

            if (!medicionGuardada) {
                logger.info("Paciente guardado, pero hubo un error al guardar la medición");
            }

            if (!datoAnaliticoGuardado) {
                logger.info("Paciente guardado, pero hubo un error al guardar los datos analíticos");
            }

            logger.info("Paciente guardado correctamente");
            volverPacientes();
        } else {
            logger.warning("Error al guardar paciente");
        }
    }

    // Rellena la ficha con la ultima medicion guardada
    private void cargarUltimaMedicion(int pacienteId) {
        java.util.List<Medicion> mediciones = medicionDAO.obtenerPorPaciente(pacienteId);

        if (mediciones.isEmpty()) {
            return;
        }

        Medicion medicion = mediciones.get(0);

        txtFechaMedicion.setText(medicion.getFecha());
        txtPesoInicial.setText(textoNumero(medicion.getPeso()));
        txtImcInicial.setText(textoNumero(medicion.getImc()));
        txtMasaMagra.setText(textoNumero(medicion.getMasaMagra()));
        txtMasaGrasa.setText(textoNumero(medicion.getMasaGrasa()));
        txtCircunferenciaCintura.setText(textoNumero(medicion.getCircunferenciaCintura()));
        txtCircunferenciaCadera.setText(textoNumero(medicion.getCircunferenciaCadera()));
        txtCircunferenciaMuslo.setText(textoNumero(medicion.getCircunferenciaMuslo()));
        txtCircunferenciaPierna.setText(textoNumero(medicion.getCircunferenciaPierna()));
        txtPliegueBiceps.setText(textoNumero(medicion.getPliegueBiceps()));
        txtPliegueTriceps.setText(textoNumero(medicion.getPliegueTriceps()));
        txtPliegueSubescapular.setText(textoNumero(medicion.getPliegueSubescapular()));
        txtPliegueSuprailiaco.setText(textoNumero(medicion.getPliegueSuprailiaco()));
        labelKcalObjetivo.setText("Kcal recomendadas: " + numeroTexto(medicion.getKcalConsumir()));
    }

    // Rellena la ficha con la ultima analitica guardada
    private void cargarDatosAnaliticos(int pacienteId) {
        DatoAnalitico dato = datoAnaliticoDAO.obtenerUltimoPorPaciente(pacienteId);

        if (dato == null) {
            return;
        }

        txtTensionArterial.setText(texto(dato.getTensionArterial()));
    }

    private Medicion crearMedicionDesdeFormulario(int pacienteId, double imc, double kcalRecomendadas) {
        Medicion medicion = new Medicion();

        medicion.setPacienteId(pacienteId);
        if (txtFechaMedicion.getText().isBlank()) {
            medicion.setFecha("Inicial");
        } else {
            medicion.setFecha(txtFechaMedicion.getText());
        }
        medicion.setSemana(0);
        medicion.setPeso(convertirDouble(txtPesoInicial.getText()));
        medicion.setImc(imc);
        medicion.setMasaMagra(convertirDouble(txtMasaMagra.getText()));
        medicion.setMasaGrasa(convertirDouble(txtMasaGrasa.getText()));
        medicion.setCircunferenciaCintura(convertirDouble(txtCircunferenciaCintura.getText()));
        medicion.setCircunferenciaCadera(convertirDouble(txtCircunferenciaCadera.getText()));
        medicion.setCircunferenciaMuslo(convertirDouble(txtCircunferenciaMuslo.getText()));
        medicion.setCircunferenciaPierna(convertirDouble(txtCircunferenciaPierna.getText()));
        medicion.setPliegueBiceps(convertirDouble(txtPliegueBiceps.getText()));
        medicion.setPliegueTriceps(convertirDouble(txtPliegueTriceps.getText()));
        medicion.setPliegueSubescapular(convertirDouble(txtPliegueSubescapular.getText()));
        medicion.setPliegueSuprailiaco(convertirDouble(txtPliegueSuprailiaco.getText()));
        medicion.setKcalConsumir(kcalRecomendadas);

        return medicion;
    }

    private DatoAnalitico crearDatoAnaliticoDesdeFormulario(int pacienteId, String fecha) {
        DatoAnalitico dato = new DatoAnalitico();

        dato.setPacienteId(pacienteId);
        if (fecha == null || fecha.isBlank()) {
            dato.setFecha("Inicial");
        } else {
            dato.setFecha(fecha);
        }
        dato.setTensionArterial(txtTensionArterial.getText());

        return dato;
    }

    private String textoNumero(double valor) {
        if (valor == 0) {
            return "";
        } else {
            return String.valueOf(valor);
        }
    }

    private String numeroTexto(double valor) {
        if (valor == 0) {
            return "-";
        } else {
            return String.valueOf(valor);
        }
    }

    private String texto(String valor) {
        if (valor == null) {
            return "";
        } else {
            return valor;
        }
    }

    // Con este método solo podemos leer, ya que editar lo voy hacer en otro botón desactiva la edicion para mostrar la ficha como consulta
    public void modoSoloLectura() {
        txtNombre.setEditable(false);
        txtApellidos.setEditable(false);
        txtFechaNacimiento.setEditable(false);
        txtDni.setEditable(false);
        txtEstadoCivil.setEditable(false);
        txtNacionalidad.setEditable(false);
        txtCodigoPostal.setEditable(false);
        txtDireccion.setEditable(false);
        txtTelefono.setEditable(false);
        txtCorreo.setEditable(false);

        txtPesoInicial.setEditable(false);
        txtTalla.setEditable(false);
        txtImcInicial.setEditable(false);
        txtMasaMagra.setEditable(false);
        txtMasaGrasa.setEditable(false);
        txtCircunferenciaCintura.setEditable(false);
        txtCircunferenciaCadera.setEditable(false);
        txtCircunferenciaMuslo.setEditable(false);
        txtCircunferenciaPierna.setEditable(false);
        txtPliegueBiceps.setEditable(false);
        txtPliegueTriceps.setEditable(false);
        txtPliegueSubescapular.setEditable(false);
        txtPliegueSuprailiaco.setEditable(false);
        comboActividadFisica.setDisable(true);
        txtTensionArterial.setEditable(false);
        txtPatologias.setEditable(false);
        txtMedicacion.setEditable(false);
        txtAntecedentesFamiliares.setEditable(false);
        comboFumador.setDisable(true);
        txtFrecuenciaFumador.setEditable(false);
        txtAlergiasIntolerancias.setEditable(false);
        desactivarFrecuenciaConsumoAlimentos();
    }

    private void actualizarCampoFrecuenciaFumador() {
        boolean esFumador = "Sí".equals(comboFumador.getValue());
        txtFrecuenciaFumador.setDisable(!esFumador);

        if (!esFumador) {
            txtFrecuenciaFumador.clear();
        }
    }

    private String valorFumador(String valor) {
        if ("Sí".equals(valor)) {
            return "Sí";
        } else {
            return "No";
        }
    }

    // metodo auxiliar para guardar paciente
    private double convertirDouble(String texto) {
        try {
            if (texto == null || texto.isEmpty()) {
                return 0;
            }

            return Double.parseDouble(texto.replace(",", "."));

        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private double calcularImc(double peso, double talla) {

        if (peso <= 0 || talla <= 0) {
            return 0;
        }

        double imc = peso / (talla * talla);

        return Math.round(imc * 100.0) / 100.0;
    }

    // Actualiza IMC, peso ideal y calorias cuando cambian los datos
    private void actualizarCalculosAutomaticos() {
        double peso = convertirDouble(txtPesoInicial.getText());
        double talla = convertirDouble(txtTalla.getText());
        double imc = calcularImc(peso, talla);
        double pesoIdeal = calcularPesoIdeal(talla);
        double kcalRecomendadas = calcularKcalRecomendadas(peso, talla, imc);

        if (imc > 0) {
            txtImcInicial.setText(String.valueOf(imc));
        }

        labelImcIdeal.setText("IMC ideal: " + numeroTexto(22));
        labelPesoIdeal.setText("Peso ideal: " + numeroTexto(pesoIdeal));
        labelKcalObjetivo.setText("Kcal recomendadas: " + numeroTexto(kcalRecomendadas));
    }

    private double calcularKcalRecomendadas(double peso, double talla, double imc) {
        int edad = calcularEdad(txtFechaNacimiento.getText());

        if (peso <= 0 || talla <= 0 || imc <= 0 || edad <= 0) {
            return 0;
        }

        double kcal = peso * 24;
        kcal = kcal * factorEdad(edad);
        kcal = kcal * factorActividad(comboActividadFisica.getValue());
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

    private String valorActividadFisica(String valor) {
        if ("Ligera".equals(valor)) {
            return "Ligera";
        } else if ("Moderada".equals(valor)) {
            return "Moderada";
        } else if ("Alta".equals(valor)) {
            return "Alta";
        } else if ("Muy alta".equals(valor)) {
            return "Muy alta";
        } else {
            return "Sedentaria";
        }
    }

    // Prepara los desplegables de frecuencia de consumo
    private void configurarCombosFrecuenciaConsumo() {
        configurarComboFrecuencia(comboConsumoTernera);
        configurarComboFrecuencia(comboConsumoPescado);
        configurarComboFrecuencia(comboConsumoPollo);
        configurarComboFrecuencia(comboConsumoCerdo);
        configurarComboFrecuencia(comboConsumoHuevo);
        configurarComboFrecuencia(comboConsumoArroz);
        configurarComboFrecuencia(comboConsumoPatatas);
        configurarComboFrecuencia(comboConsumoVerduras);
        configurarComboFrecuencia(comboConsumoLegumbres);
        configurarComboFrecuencia(comboConsumoLacteos);
        configurarComboFrecuencia(comboConsumoFrutosSecos);
        configurarComboFrecuencia(comboConsumoEmbutidos);
        configurarComboFrecuencia(comboConsumoFrutas);
    }

    private void configurarComboFrecuencia(ComboBox<String> combo) {
        combo.setItems(FXCollections.observableArrayList(
                "1 vez por semana", "2-3 veces por semana", "Diario"));
        combo.setValue("1 vez por semana");
    }

    // Junta los datos de consumo de alimentos en un solo texto
    private String crearTextoFrecuenciaConsumoAlimentos() {
        StringBuilder texto = new StringBuilder();

        agregarLineaConsumo(texto, "ternera", txtConsumoTernera, comboConsumoTernera);
        agregarLineaConsumo(texto, "pescado", txtConsumoPescado, comboConsumoPescado);
        agregarLineaConsumo(texto, "pollo", txtConsumoPollo, comboConsumoPollo);
        agregarLineaConsumo(texto, "cerdo", txtConsumoCerdo, comboConsumoCerdo);
        agregarLineaConsumo(texto, "huevo", txtConsumoHuevo, comboConsumoHuevo);
        agregarLineaConsumo(texto, "arroz", txtConsumoArroz, comboConsumoArroz);
        agregarLineaConsumo(texto, "patatas", txtConsumoPatatas, comboConsumoPatatas);
        agregarLineaConsumo(texto, "verduras", txtConsumoVerduras, comboConsumoVerduras);
        agregarLineaConsumo(texto, "legumbres", txtConsumoLegumbres, comboConsumoLegumbres);
        agregarLineaConsumo(texto, "lacteos", txtConsumoLacteos, comboConsumoLacteos);
        agregarLineaConsumo(texto, "frutos_secos", txtConsumoFrutosSecos, comboConsumoFrutosSecos);
        agregarLineaConsumo(texto, "embutidos", txtConsumoEmbutidos, comboConsumoEmbutidos);
        agregarLineaConsumo(texto, "frutas", txtConsumoFrutas, comboConsumoFrutas);

        return texto.toString();
    }

    private void agregarLineaConsumo(StringBuilder texto, String clave, TextField campo, ComboBox<String> combo) {
        texto.append(clave);
        texto.append("::");
        texto.append(limpiarTextoConsumo(campo.getText()));
        texto.append("::");
        texto.append(valorFrecuencia(combo.getValue()));
        texto.append("\n");
    }

    private String limpiarTextoConsumo(String valor) {
        if (valor == null) {
            return "";
        } else {
            return valor.replace("\n", " ").replace("::", " ").trim();
        }
    }

    private String valorFrecuencia(String valor) {
        if ("2-3 veces por semana".equals(valor)) {
            return "2-3 veces por semana";
        } else if ("Diario".equals(valor)) {
            return "Diario";
        } else {
            return "1 vez por semana";
        }
    }

    // Recupera el texto de consumo y lo reparte por los campos
    private void cargarFrecuenciaConsumoAlimentos(String texto) {
        if (texto == null || texto.isBlank()) {
            return;
        }

        String[] lineas = texto.split("\\n");

        for (String linea : lineas) {
            String[] partes = linea.split("::", -1);

            if (partes.length >= 3) {
                cargarLineaConsumo(partes[0], partes[1], partes[2]);
            }
        }
    }

    private void cargarLineaConsumo(String clave, String detalle, String frecuencia) {
        if ("ternera".equals(clave)) {
            ponerConsumo(txtConsumoTernera, comboConsumoTernera, detalle, frecuencia);
        } else if ("pescado".equals(clave)) {
            ponerConsumo(txtConsumoPescado, comboConsumoPescado, detalle, frecuencia);
        } else if ("pollo".equals(clave)) {
            ponerConsumo(txtConsumoPollo, comboConsumoPollo, detalle, frecuencia);
        } else if ("cerdo".equals(clave)) {
            ponerConsumo(txtConsumoCerdo, comboConsumoCerdo, detalle, frecuencia);
        } else if ("huevo".equals(clave)) {
            ponerConsumo(txtConsumoHuevo, comboConsumoHuevo, detalle, frecuencia);
        } else if ("arroz".equals(clave)) {
            ponerConsumo(txtConsumoArroz, comboConsumoArroz, detalle, frecuencia);
        } else if ("patatas".equals(clave)) {
            ponerConsumo(txtConsumoPatatas, comboConsumoPatatas, detalle, frecuencia);
        } else if ("verduras".equals(clave)) {
            ponerConsumo(txtConsumoVerduras, comboConsumoVerduras, detalle, frecuencia);
        } else if ("legumbres".equals(clave)) {
            ponerConsumo(txtConsumoLegumbres, comboConsumoLegumbres, detalle, frecuencia);
        } else if ("lacteos".equals(clave)) {
            ponerConsumo(txtConsumoLacteos, comboConsumoLacteos, detalle, frecuencia);
        } else if ("frutos_secos".equals(clave)) {
            ponerConsumo(txtConsumoFrutosSecos, comboConsumoFrutosSecos, detalle, frecuencia);
        } else if ("embutidos".equals(clave)) {
            ponerConsumo(txtConsumoEmbutidos, comboConsumoEmbutidos, detalle, frecuencia);
        } else if ("frutas".equals(clave)) {
            ponerConsumo(txtConsumoFrutas, comboConsumoFrutas, detalle, frecuencia);
        }
    }

    private void ponerConsumo(TextField campo, ComboBox<String> combo, String detalle, String frecuencia) {
        campo.setText(texto(detalle));
        combo.setValue(valorFrecuencia(frecuencia));
    }

    private void desactivarFrecuenciaConsumoAlimentos() {
        txtConsumoTernera.setEditable(false);
        comboConsumoTernera.setDisable(true);
        txtConsumoPescado.setEditable(false);
        comboConsumoPescado.setDisable(true);
        txtConsumoPollo.setEditable(false);
        comboConsumoPollo.setDisable(true);
        txtConsumoCerdo.setEditable(false);
        comboConsumoCerdo.setDisable(true);
        txtConsumoHuevo.setEditable(false);
        comboConsumoHuevo.setDisable(true);
        txtConsumoArroz.setEditable(false);
        comboConsumoArroz.setDisable(true);
        txtConsumoPatatas.setEditable(false);
        comboConsumoPatatas.setDisable(true);
        txtConsumoVerduras.setEditable(false);
        comboConsumoVerduras.setDisable(true);
        txtConsumoLegumbres.setEditable(false);
        comboConsumoLegumbres.setDisable(true);
        txtConsumoLacteos.setEditable(false);
        comboConsumoLacteos.setDisable(true);
        txtConsumoFrutosSecos.setEditable(false);
        comboConsumoFrutosSecos.setDisable(true);
        txtConsumoEmbutidos.setEditable(false);
        comboConsumoEmbutidos.setDisable(true);
        txtConsumoFrutas.setEditable(false);
        comboConsumoFrutas.setDisable(true);
    }

    @FXML
    private void volver() {
        logger.info("Volver a principal");
    }

    @FXML
    private void irInicio() {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/vista/principal.fxml"));

            Stage ventana = (Stage) txtNombre.getScene().getWindow();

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

            Stage ventana = (Stage) txtNombre.getScene().getWindow();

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

            Stage ventana = (Stage) txtNombre.getScene().getWindow();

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
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/vista/recetas.fxml"));

            Stage ventana = (Stage) txtNombre.getScene().getWindow();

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

    private double calcularPesoIdeal(double talla) {

        if (talla <= 0) {
            return 0;
        }

        double pesoIdeal = 22 * (talla * talla);

        return Math.round(pesoIdeal * 100.0) / 100.0;
    }

    @FXML
    private void volverPacientes() {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/vista/pacientes.fxml"));

            Stage ventana = (Stage) txtNombre.getScene().getWindow();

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
    private void cerrarSesion() {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/vista/login.fxml"));

            Stage ventana = (Stage) txtNombre.getScene().getWindow();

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
    private void irConfiguracion() {
        try {
            FXMLLoader cargador = new FXMLLoader(getClass().getResource("/vista/configuracion.fxml"));

            Stage ventana = (Stage) txtNombre.getScene().getWindow();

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
