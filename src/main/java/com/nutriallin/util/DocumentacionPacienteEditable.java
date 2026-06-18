package com.nutriallin.util;

import com.nutriallin.dao.PlanDieteticoDAO;
import com.nutriallin.modelo.Consulta;
import com.nutriallin.modelo.Paciente;
import com.nutriallin.modelo.PlanDietetico;

import org.odftoolkit.simple.TextDocument;
import org.odftoolkit.simple.draw.FrameRectangle;
import org.odftoolkit.simple.draw.Image;
import org.odftoolkit.simple.style.Border;
import org.odftoolkit.simple.style.Font;
import org.odftoolkit.simple.style.MasterPage;
import org.odftoolkit.simple.style.StyleTypeDefinitions;
import org.odftoolkit.simple.table.Cell;
import org.odftoolkit.simple.table.Table;
import org.odftoolkit.simple.text.Paragraph;
import org.odftoolkit.odfdom.type.Color;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

// Genera el documento editable del paciente en formato ODT usando ODF Toolkit
public class DocumentacionPacienteEditable {

    private static final Path rutaLogo = Path.of("src/main/resources/img/logo_nutriallin.png");
    private static final Path rutaIcono = Path.of("src/main/resources/img/icono_nutriallin.png");
    private static final double anchoPaginaHorizontal = 297;
    private static final double altoPaginaHorizontal = 210;
    private static final double margenPagina = 11;
    private static final double anchoTablaPlan = 275;
    private static final double anchoColumnaComida = 30;
    private static final double anchoColumnaDia = 35;

    private static final Font fuenteTitulo =
            new Font("Arial", StyleTypeDefinitions.FontStyle.BOLD, 16);
    private static final Font fuenteSubtitulo =
            new Font("Arial", StyleTypeDefinitions.FontStyle.BOLD, 14);
    private static final Font fuenteNormal =
            new Font("Arial", StyleTypeDefinitions.FontStyle.REGULAR, 11);
    private static final Font fuenteCelda =
            new Font("Arial", StyleTypeDefinitions.FontStyle.REGULAR, 9);
    private static final Font fuenteCeldaNegrita =
            new Font("Arial", StyleTypeDefinitions.FontStyle.BOLD, 9);

    private static final Border bordeCelda = new Border(
            Color.valueOf("#555555"),
            0.5,
            StyleTypeDefinitions.SupportedLinearMeasure.PT);

    private DocumentacionPacienteEditable() {
    }

    // Crea el archivo ODT con datos, recomendaciones y plan semanal
    public static void generar(Path destino, Paciente paciente, List<Consulta> consultas) throws IOException {
        Consulta ultimaConsulta = DocumentacionPacienteComun.obtenerUltimaConsulta(consultas);

        TextDocument documento = null;
        try {
            documento = TextDocument.newTextDocument();
            configurarPaginaHorizontal(documento);
            escribirLogo(documento);
            escribirParrafo(documento, "DOCUMENTACION PARA EL PACIENTE", fuenteTitulo);
            escribirDatosPaciente(documento, paciente, ultimaConsulta);
            escribirRecomendaciones(documento, ultimaConsulta);
            escribirFirma(documento);
            documento.addPageBreak();
            escribirPlanSemanal(documento, ultimaConsulta);
            documento.save(destino.toFile());
        } catch (Exception e) {
            throw new IOException("No se pudo generar el documento ODT.", e);
        } finally {
            if (documento != null) {
                documento.close();
            }
        }
    }

    // Configura la pagina en horizontal para que la tabla semanal tenga espacio
    private static void configurarPaginaHorizontal(TextDocument documento) throws Exception {
        MasterPage pagina = MasterPage.getOrCreateMasterPage(documento, "Standard");
        pagina.setPageWidth(anchoPaginaHorizontal);
        pagina.setPageHeight(altoPaginaHorizontal);
        pagina.setMargins(margenPagina, margenPagina, margenPagina, margenPagina);
        pagina.setPrintOrientation(StyleTypeDefinitions.PrintOrientation.LANDSCAPE);
    }

    // Inserta el icono o logo si existe en la carpeta de recursos
    private static void escribirLogo(TextDocument documento) throws Exception {
        Path imagen = rutaImagen();

        if (!Files.exists(imagen)) {
            return;
        }

        Paragraph parrafo = documento.addParagraph("");
        Image logo = Image.newImage(parrafo, imagen.toUri());
        logo.setRectangle(new FrameRectangle("0cm", "0cm", "2.7cm", "0.75cm"));
    }

    // Escribe la informacion basica del paciente
    private static void escribirDatosPaciente(TextDocument documento, Paciente paciente, Consulta ultimaConsulta) {
        escribirParrafo(documento,
                "Don/Doña: " + paciente.getNombreCompleto()
                        + "    Edad: " + DocumentacionPacienteComun.texto(paciente.getEdadTexto()),
                fuenteNormal);
        escribirParrafo(documento,
                "Fecha: " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                        + "    DNI: " + DocumentacionPacienteComun.texto(paciente.getDni()),
                fuenteNormal);
        escribirParrafo(documento,
                "Motivo: " + DocumentacionPacienteComun.textoMotivoConsulta(ultimaConsulta)
                        + "    Correo: " + DocumentacionPacienteComun.texto(paciente.getCorreo()),
                fuenteNormal);
    }

    // Escribe las recomendaciones de la ultima consulta
    private static void escribirRecomendaciones(TextDocument documento, Consulta ultimaConsulta) {
        escribirParrafo(documento, "Recomendaciones", fuenteSubtitulo);

        if (ultimaConsulta == null || !DocumentacionPacienteComun.tieneTexto(ultimaConsulta.getRecomendaciones())) {
            escribirParrafo(documento, "No hay recomendaciones registradas en la última consulta.", fuenteNormal);
            return;
        }

        for (String linea : ultimaConsulta.getRecomendaciones().split("\\R")) {
            escribirParrafo(documento, linea, fuenteNormal);
        }
    }

    // Reserva un espacio sencillo para la firma del nutricionista
    private static void escribirFirma(TextDocument documento) {
        escribirParrafo(documento, "", fuenteNormal);
        escribirParrafo(documento, "", fuenteNormal);
        escribirParrafo(documento, "Firma del Nutricionista", fuenteNormal);
        escribirParrafo(documento, "______________________________", fuenteNormal);
    }

    // Escribe el plan dietetico semanal en una tabla editable
    private static void escribirPlanSemanal(TextDocument documento, Consulta ultimaConsulta) {
        escribirParrafo(documento, "Plan dietético", fuenteSubtitulo);

        if (ultimaConsulta == null) {
            escribirParrafo(documento, "No hay consultas registradas para este paciente.", fuenteNormal);
            return;
        }

        PlanDieteticoDAO planDieteticoDAO = new PlanDieteticoDAO();
        List<PlanDietetico> plan = planDieteticoDAO.obtenerPorConsulta(ultimaConsulta.getId());

        if (plan.isEmpty()) {
            escribirParrafo(documento, "No hay plan dietético registrado en la última consulta.", fuenteNormal);
            return;
        }

        Table tabla = Table.newTable(documento,
                DocumentacionPacienteComun.comidas.length + 1,
                DocumentacionPacienteComun.dias.length + 1);
        tabla.setTableName("PlanDietetico");
        tabla.setWidth(anchoTablaPlan);
        tabla.getColumnByIndex(0).setWidthWidthoutRelative(anchoColumnaComida);

        for (int columna = 1; columna <= DocumentacionPacienteComun.dias.length; columna++) {
            tabla.getColumnByIndex(columna).setWidthWidthoutRelative(anchoColumnaDia);
        }

        escribirCeldaTexto(tabla.getCellByPosition(0, 0), "", fuenteCeldaNegrita);

        for (int indiceDia = 0; indiceDia < DocumentacionPacienteComun.dias.length; indiceDia++) {
            escribirCeldaTexto(tabla.getCellByPosition(indiceDia + 1, 0),
                    DocumentacionPacienteComun.dias[indiceDia],
                    fuenteCeldaNegrita);
        }

        for (int indiceComida = 0; indiceComida < DocumentacionPacienteComun.comidas.length; indiceComida++) {
            escribirCeldaTexto(tabla.getCellByPosition(0, indiceComida + 1),
                    DocumentacionPacienteComun.comidas[indiceComida],
                    fuenteCeldaNegrita);

            for (int indiceDia = 0; indiceDia < DocumentacionPacienteComun.dias.length; indiceDia++) {
                escribirCeldaPlan(tabla.getCellByPosition(indiceDia + 1, indiceComida + 1),
                        plan,
                        DocumentacionPacienteComun.dias[indiceDia],
                        DocumentacionPacienteComun.comidas[indiceComida]);
            }
        }
    }

    // Rellena una celda con las recetas que coinciden con el dia y tipo de comida
    private static void escribirCeldaPlan(Cell celda, List<PlanDietetico> plan, String dia, String comida) {
        prepararCelda(celda);
        boolean hayContenido = false;

        for (PlanDietetico item : plan) {
            if (DocumentacionPacienteComun.mismoTexto(item.getDiaSemana(), dia)
                    && DocumentacionPacienteComun.mismoTexto(item.getTipoComida(), comida)) {
                hayContenido = true;

                Paragraph nombre = celda.addParagraph(DocumentacionPacienteComun.texto(item.getNombreReceta()));
                nombre.setFont(fuenteCeldaNegrita);

                if (DocumentacionPacienteComun.tieneTexto(item.getIngredientesReceta())) {
                    Paragraph ingredientes = celda.addParagraph("Ingredientes: " + item.getIngredientesReceta());
                    ingredientes.setFont(fuenteCelda);
                }

                if (DocumentacionPacienteComun.tieneTexto(item.getPreparacionReceta())) {
                    Paragraph preparacion = celda.addParagraph("Preparación: " + item.getPreparacionReceta());
                    preparacion.setFont(fuenteCelda);
                }
            }
        }

        if (!hayContenido) {
            Paragraph vacio = celda.addParagraph("-");
            vacio.setFont(fuenteCelda);
        }
    }

    private static void escribirCeldaTexto(Cell celda, String texto, Font fuente) {
        prepararCelda(celda);
        celda.setDisplayText(texto);
        celda.setFont(fuente);
    }

    // Aplica formato basico a cada celda para que el plan sea legible y editable
    private static void prepararCelda(Cell celda) {
        celda.removeContent();
        celda.setTextWrapped(true);
        celda.setVerticalAlignment(StyleTypeDefinitions.VerticalAlignmentType.TOP);
        celda.setBorders(StyleTypeDefinitions.CellBordersType.ALL_FOUR, bordeCelda);
    }

    private static void escribirParrafo(TextDocument documento, String texto, Font fuente) {
        String contenido = "";
        if (texto != null) {
            contenido = texto;
        }

        Paragraph parrafo = documento.addParagraph(contenido);
        parrafo.setFont(fuente);
    }

    // Usa primero el icono compacto y, si no existe, utiliza el logo completo
    private static Path rutaImagen() {
        if (Files.exists(rutaIcono)) {
            return rutaIcono;
        }

        return rutaLogo;
    }

}
