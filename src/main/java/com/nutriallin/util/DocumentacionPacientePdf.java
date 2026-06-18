package com.nutriallin.util;

import com.nutriallin.dao.PlanDieteticoDAO;
import com.nutriallin.modelo.Consulta;
import com.nutriallin.modelo.Paciente;
import com.nutriallin.modelo.PlanDietetico;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


public class DocumentacionPacientePdf {

    private static final Path rutaLogo = Path.of("src/main/resources/img/logo_nutriallin.png");
    private static final float margen = 24;
    private static final float tamanoTexto = 9;
    private static final float tamanoTitulo = 12;
    private static final float tamanoTabla = 7.5f;
    private static final float saltoLinea = 12;
    private static final float anchoLogo = 110;
    private static final float altoCabeceraTabla = 24;
    private static final float altoFilaTabla = 74;
    private static final int maxLineasCelda = 8;
    private static final float saltoLineaCelda = 8.5f;

    private static final PDType1Font fuenteNormal =
            new PDType1Font(Standard14Fonts.FontName.HELVETICA);
    private static final PDType1Font fuenteNegrita =
            new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

    private DocumentacionPacientePdf() {
    }

    // Crea el PDF completo con datos, recomendaciones y plan semanal
    public static void generar(Path destino, Paciente paciente, List<Consulta> consultas) throws IOException {
        try (PDDocument documento = new PDDocument()) {
            EstadoPdf estado = new EstadoPdf(documento);
            nuevaPagina(estado);

            Consulta ultimaConsulta = DocumentacionPacienteComun.obtenerUltimaConsulta(consultas);

            escribirPrimeraPagina(estado, paciente, ultimaConsulta);
            dibujarFirmaNutricionista(estado);
            escribirPaginaPlan(estado, ultimaConsulta);

            estado.contenido.close();
            documento.save(destino.toFile());
        }
    }

    private static void escribirPrimeraPagina(EstadoPdf estado, Paciente paciente, Consulta ultimaConsulta)
            throws IOException {

        dibujarLogo(estado);
        escribirLinea(estado, "DOCUMENTACION PARA EL PACIENTE", fuenteNegrita, tamanoTitulo);
        dejarEspacio(estado, 6);

        escribirDatosPaciente(estado, paciente, ultimaConsulta);
        dejarEspacio(estado, 8);

        escribirLinea(estado, "Recomendaciones", fuenteNegrita, tamanoTitulo);
        dejarEspacio(estado, 5);
        escribirRecomendacionesUltimaConsulta(estado, ultimaConsulta);
    }

    private static void escribirDatosPaciente(EstadoPdf estado, Paciente paciente, Consulta ultimaConsulta)
            throws IOException {

        escribirLineaConTextoDerecha(estado,
                "Don/Doña: " + paciente.getNombreCompleto(),
                "Edad: " + DocumentacionPacienteComun.texto(paciente.getEdadTexto()));
        escribirLineaConTextoDerecha(estado,
                "Fecha: " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                "DNI: " + DocumentacionPacienteComun.texto(paciente.getDni()));
        escribirLineaConTextoDerecha(estado,
                "Motivo: " + DocumentacionPacienteComun.textoMotivoConsulta(ultimaConsulta),
                "Correo: " + DocumentacionPacienteComun.texto(paciente.getCorreo()));
    }

    private static void escribirPaginaPlan(EstadoPdf estado, Consulta ultimaConsulta) throws IOException {
        nuevaPagina(estado);
        escribirLinea(estado, "Plan dietético", fuenteNegrita, tamanoTitulo);
        dejarEspacio(estado, 8);
        escribirPlanSemanal(estado, ultimaConsulta);
    }

    // Escribe la tabla semanal del plan dietetico de la ultima consulta.
    private static void escribirPlanSemanal(EstadoPdf estado, Consulta ultimaConsulta) throws IOException {
        if (ultimaConsulta == null) {
            escribirLinea(estado, "No hay consultas registradas para este paciente.", fuenteNormal, tamanoTexto);
            return;
        }

        PlanDieteticoDAO planDieteticoDAO = new PlanDieteticoDAO();
        List<PlanDietetico> plan = planDieteticoDAO.obtenerPorConsulta(ultimaConsulta.getId());

        if (plan.isEmpty()) {
            escribirLinea(estado, "No hay plan dietético registrado en la última consulta.",
                    fuenteNormal, tamanoTexto);
            return;
        }

        float anchoTotal = estado.anchoPagina - (margen * 2);
        float anchoComida = 75;
        float anchoDia = (anchoTotal - anchoComida) / DocumentacionPacienteComun.dias.length;

        escribirCabeceraSemanal(estado, anchoComida, anchoDia);

        for (String comida : DocumentacionPacienteComun.comidas) {
            List<List<String>> textosPorDia = new ArrayList<>();

            for (String dia : DocumentacionPacienteComun.dias) {
                String contenido = construirContenidoCelda(plan, dia, comida);
                List<String> lineas = limitarLineas(partirTexto(contenido, 26), maxLineasCelda);
                textosPorDia.add(lineas);
            }

            escribirFilaSemanal(estado, comida, textosPorDia, anchoComida, anchoDia, altoFilaTabla);
        }
    }

    // Prepara el texto que va dentro de cada celda del plan
    private static String construirContenidoCelda(List<PlanDietetico> plan, String dia, String comida) {
        StringBuilder contenido = new StringBuilder();

        for (PlanDietetico item : plan) {
            if (DocumentacionPacienteComun.mismoTexto(item.getDiaSemana(), dia)
                    && DocumentacionPacienteComun.mismoTexto(item.getTipoComida(), comida)) {
                if (contenido.length() > 0) {
                    contenido.append("\n");
                }

                contenido.append(DocumentacionPacienteComun.texto(item.getNombreReceta()));

                if (DocumentacionPacienteComun.tieneTexto(item.getIngredientesReceta())) {
                    contenido.append("\nIng: ").append(item.getIngredientesReceta().trim());
                }

                if (DocumentacionPacienteComun.tieneTexto(item.getPreparacionReceta())) {
                    contenido.append("\nPrep: ").append(item.getPreparacionReceta().trim());
                }
            }
        }

        if (contenido.length() == 0) {
            return "-";
        }

        return contenido.toString();
    }

    // Dibuja la primera fila de la tabla con los dias de la semana
    private static void escribirCabeceraSemanal(EstadoPdf estado, float anchoComida, float anchoDia) throws IOException {
        float alto = altoCabeceraTabla;
        float x = margen;
        float yTop = estado.y;
        dibujarCelda(estado, x, yTop, anchoComida, alto);
        x = x + anchoComida;

        for (String dia : DocumentacionPacienteComun.dias) {
            dibujarCelda(estado, x, yTop, anchoDia, alto);
            escribirTextoEn(estado, x + 5, yTop - 15, dia, fuenteNegrita, tamanoTabla);
            x = x + anchoDia;
        }

        estado.y = estado.y - alto;
    }

    // Dibuja una fila completa de la tabla para un tipo de comida
    private static void escribirFilaSemanal(
            EstadoPdf estado,
            String comida,
            List<List<String>> textosPorDia,
            float anchoComida,
            float anchoDia,
            float altoFila) throws IOException {

        float x = margen;
        float yTop = estado.y;
        dibujarCelda(estado, x, yTop, anchoComida, altoFila);
        escribirTextoEn(estado, x + 5, yTop - 15, comida, fuenteNegrita, tamanoTabla);
        x = x + anchoComida;

        for (List<String> lineas : textosPorDia) {
            dibujarCelda(estado, x, yTop, anchoDia, altoFila);
            escribirLineasEnCelda(estado, x + 4, yTop - 11, lineas);
            x = x + anchoDia;
        }

        estado.y = estado.y - altoFila;
    }

    // Escribe varias lineas dentro de una celda sin cambiar el borde de la tabla
    private static void escribirLineasEnCelda(EstadoPdf estado, float x, float y, List<String> lineas)
            throws IOException {

        float yLinea = y;

        for (String linea : lineas) {
            escribirTextoEn(estado, x, yLinea, linea, fuenteNormal, tamanoTabla);
            yLinea = yLinea - saltoLineaCelda;
        }
    }

    private static void dibujarCelda(EstadoPdf estado, float x, float yTop, float ancho, float alto) throws IOException {
        estado.contenido.addRect(x, yTop - alto, ancho, alto);
        estado.contenido.stroke();
    }

    // Escribe las recomendaciones de la ultima consulta del paciente
    private static void escribirRecomendacionesUltimaConsulta(EstadoPdf estado, Consulta ultimaConsulta)
            throws IOException {

        if (ultimaConsulta == null) {
            escribirLinea(estado, "No hay recomendaciones registradas.", fuenteNormal, tamanoTexto);
            return;
        }

        String recomendaciones = ultimaConsulta.getRecomendaciones();

        if (recomendaciones == null || recomendaciones.isBlank()) {
            escribirLinea(estado, "No hay recomendaciones registradas en la última consulta.",
                    fuenteNormal, tamanoTexto);
            return;
        }

        for (String linea : partirTexto(recomendaciones.trim(), 130)) {
            escribirLinea(estado, linea, fuenteNormal, tamanoTexto);
        }
    }

    // Dibuja el logo en la cabecera del PDF si existe el archivo
    private static void dibujarLogo(EstadoPdf estado) throws IOException {
        if (!Files.exists(rutaLogo)) {
            return;
        }

        BufferedImage logo = ImageIO.read(rutaLogo.toFile());

        if (logo == null) {
            return;
        }

        PDImageXObject imagenLogo = LosslessFactory.createFromImage(estado.documento, logo);
        float altoLogo = anchoLogo * logo.getHeight() / logo.getWidth();
        estado.contenido.drawImage(imagenLogo, margen, estado.y - altoLogo, anchoLogo, altoLogo);
        estado.y = estado.y - altoLogo - 8;
    }

    // Coloca la zona de firma del nutricionista al final de la pagina
    private static void dibujarFirmaNutricionista(EstadoPdf estado) throws IOException {
        if (estado.y < 70) {
            nuevaPagina(estado);
        }

        float anchoLinea = 190;
        float x = estado.anchoPagina - margen - anchoLinea;
        float yTexto = 105;
        float yLinea = yTexto - 58;

        estado.contenido.beginText();
        estado.contenido.setFont(fuenteNormal, tamanoTexto);
        estado.contenido.newLineAtOffset(x, yTexto);
        estado.contenido.showText("Firma del Nutricionista");
        estado.contenido.endText();

        estado.contenido.moveTo(x, yLinea);
        estado.contenido.lineTo(x + anchoLinea, yLinea);
        estado.contenido.stroke();
    }

    private static void escribirLinea(EstadoPdf estado, String texto, PDType1Font fuente, float tamano)
            throws IOException {

        asegurarEspacio(estado, 65);

        estado.contenido.beginText();
        estado.contenido.setFont(fuente, tamano);
        estado.contenido.newLineAtOffset(margen, estado.y);
        estado.contenido.showText(limpiar(texto));
        estado.contenido.endText();

        estado.y = estado.y - saltoLinea;
    }

    private static void escribirLineaConTextoDerecha(EstadoPdf estado, String izquierda, String derecha)
            throws IOException {

        asegurarEspacio(estado, 65);

        estado.contenido.beginText();
        estado.contenido.setFont(fuenteNormal, tamanoTexto);
        estado.contenido.newLineAtOffset(margen, estado.y);
        estado.contenido.showText(limpiar(izquierda));
        estado.contenido.endText();

        estado.contenido.beginText();
        estado.contenido.setFont(fuenteNormal, tamanoTexto);
        estado.contenido.newLineAtOffset(360, estado.y);
        estado.contenido.showText(limpiar(derecha));
        estado.contenido.endText();

        estado.y = estado.y - saltoLinea;
    }

    private static void escribirTextoEn(
            EstadoPdf estado,
            float x,
            float y,
            String texto,
            PDType1Font fuente,
            float tamano) throws IOException {

        estado.contenido.beginText();
        estado.contenido.setFont(fuente, tamano);
        estado.contenido.newLineAtOffset(x, y);
        estado.contenido.showText(limpiar(texto));
        estado.contenido.endText();
    }

    // Crea una pagina horizontal y prepara el punto inicial de escritura
    private static void nuevaPagina(EstadoPdf estado) throws IOException {
        if (estado.contenido != null) {
            estado.contenido.close();
        }

        PDPage pagina = new PDPage(new PDRectangle(PDRectangle.A4.getHeight(), PDRectangle.A4.getWidth()));
        estado.documento.addPage(pagina);
        estado.contenido = new PDPageContentStream(estado.documento, pagina);
        estado.anchoPagina = pagina.getMediaBox().getWidth();
        estado.y = pagina.getMediaBox().getHeight() - margen;
    }

    // Salta a una pagina nueva si no queda espacio suficiente
    private static void asegurarEspacio(EstadoPdf estado, float espacioNecesario) throws IOException {
        if (estado.y - espacioNecesario < 62) {
            nuevaPagina(estado);
        }
    }

    // Evita que una receta demasiado larga se salga de la celda del plan
    private static List<String> limitarLineas(List<String> lineas, int maximoLineas) {
        if (lineas.size() <= maximoLineas) {
            return lineas;
        }

        List<String> resultado = new ArrayList<>();
        for (int i = 0; i < maximoLineas; i++) {
            resultado.add(lineas.get(i));
        }

        resultado.set(maximoLineas - 1, "...");
        return resultado;
    }

    private static void dejarEspacio(EstadoPdf estado, float espacio) {
        estado.y = estado.y - espacio;
    }

    // Divide textos largos respetando palabras para que PDFBox pueda escribirlos por lineas
    private static List<String> partirTexto(String texto, int maximoCaracteres) {
        List<String> lineas = new ArrayList<>();
        String[] parrafos = texto.split("\\R");

        for (String parrafo : parrafos) {
            String pendiente = parrafo.trim();

            if (pendiente.isEmpty()) {
                lineas.add("");
            }

            while (!pendiente.isEmpty()) {
                if (pendiente.length() <= maximoCaracteres) {
                    lineas.add(pendiente);
                    pendiente = "";
                } else {
                    int corte = pendiente.lastIndexOf(" ", maximoCaracteres);

                    if (corte <= 0) {
                        corte = maximoCaracteres;
                    }

                    lineas.add(pendiente.substring(0, corte).trim());
                    pendiente = pendiente.substring(corte).trim();
                }
            }
        }

        return lineas;
    }

    // Sustituye caracteres que las fuentes basicas de PDFBox no siempre soportan
    private static String limpiar(String texto) {
        if (texto == null) {
            return "";
        }

        return texto
                .replace("\r", " ")
                .replace("\n", " ")
                .replace("–", "-")
                .replace("—", "-")
                .replace("“", "\"")
                .replace("”", "\"")
                .replace("’", "'")
                .replace("•", "-");
    }

    // Guarda la pagina actual, el stream de escritura y la posicion vertical del cursor
    private static class EstadoPdf {
        private final PDDocument documento;
        private PDPageContentStream contenido;
        private float anchoPagina;
        private float y;

        private EstadoPdf(PDDocument documento) {
            this.documento = documento;
        }
    }
}
