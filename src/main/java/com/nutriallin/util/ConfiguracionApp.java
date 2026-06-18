package com.nutriallin.util;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBoxBase;
import javafx.scene.control.Control;
import javafx.scene.control.Labeled;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputControl;
import javafx.scene.layout.Region;
import javafx.scene.shape.Circle;

import java.util.prefs.Preferences;

// Guarda y aplica las preferencias visuales de la aplicacion
public class ConfiguracionApp {

    private static final Preferences prefs = Preferences.userNodeForPackage(ConfiguracionApp.class);

    private static final String claveTema = "tema";
    private static final String claveFuente = "fuente";

    private ConfiguracionApp() {
    }

    public static String getTema() {
        return prefs.get(claveTema, "Claro");
    }

    public static void setTema(String tema) {
        prefs.put(claveTema, tema);
    }

    public static String getFuente() {
        return prefs.get(claveFuente, "Est\u00e1ndar");
    }

    public static void setFuente(String fuente) {
        prefs.put(claveFuente, fuente);
    }

    // Aplica el tema y la fuente guardados a una escena
    public static void aplicar(Scene escena) {
        if (escena == null || escena.getRoot() == null) {
            return;
        }

        String tema = getTema();
        String fuente = getFuente();

        escena.getRoot().getStyleClass().removeAll("tema-claro", "tema-oscuro");
        if ("Oscuro".equals(tema)) {
            escena.getRoot().getStyleClass().add("tema-oscuro");
        } else {
            escena.getRoot().getStyleClass().add("tema-claro");
        }

        String css = ConfiguracionApp.class.getResource("/css/preferencias.css").toExternalForm();
        if (!escena.getStylesheets().contains(css)) {
            escena.getStylesheets().add(css);
        }

        escena.getRoot().setStyle(
                "-fx-font-size: " + tamanoFuente(fuente) + "px;"
                        + "-fx-accent: " + colorAcento() + ";"
                        + "-fx-focus-color: " + colorAcento() + ";"
                        + "-fx-faint-focus-color: transparent;"
                        + "-fx-base: " + baseTema(tema) + ";"
                        + "-fx-control-inner-background: " + fondoControl(tema) + ";");

        aplicarTemaANodos(escena.getRoot(), tema);
    }

    private static int tamanoFuente(String fuente) {
        return switch (fuente) {
            case "Grande" -> 15;
            case "Gigante" -> 18;
            default -> 12;
        };
    }

    private static String colorAcento() {
        return "#0b63ce";
    }

    private static String baseTema(String tema) {
        if ("Oscuro".equals(tema)) {
            return "#172033";
        } else {
            return "#ffffff";
        }
    }

    private static String fondoControl(String tema) {
        if ("Oscuro".equals(tema)) {
            return "#111827";
        } else {
            return "#ffffff";
        }
    }

    // Recorre la pantalla para adaptar los controles al tema elegido
    private static void aplicarTemaANodos(Node nodo, String tema) {
        boolean oscuro = "Oscuro".equals(tema);

        if (nodo instanceof Labeled labeled && !(nodo instanceof Button)) {
            labeled.setStyle(labeled.getStyle() + textoLabel(nodo, oscuro));
        }

        if (nodo instanceof TextInputControl controlTexto) {
            controlTexto.setStyle(controlTexto.getStyle() + estiloCampo(oscuro));
        }

        if (nodo instanceof ComboBoxBase<?> combo) {
            combo.setStyle(combo.getStyle() + estiloCampo(oscuro));
        }

        if (nodo instanceof TableView<?> tabla) {
            tabla.setStyle(tabla.getStyle() + estiloTabla(oscuro));
        }

        if (nodo instanceof ListView<?> lista) {
            lista.setStyle(lista.getStyle() + estiloTabla(oscuro));
        }

        if (nodo instanceof ScrollPane scrollPane) {
            scrollPane.setStyle(scrollPane.getStyle() + estiloScrollPane(oscuro));

            if (scrollPane.getContent() != null) {
                aplicarTemaANodos(scrollPane.getContent(), tema);
            }
        }

        if (nodo instanceof Circle circulo) {
            circulo.setStyle(circulo.getStyle() + estiloCirculo(oscuro));
        }

        if (nodo instanceof Button boton) {
            if (esBotonTransparente(boton)) {
                boton.setStyle(boton.getStyle() + textoBoton(oscuro));
            } else {
                boton.setStyle(boton.getStyle() + estiloBoton(boton, oscuro));
            }
        }

        if (nodo instanceof Region region && esPanelConFondo(region)) {
            region.setStyle(region.getStyle() + estiloPanel(oscuro));
        }

        if (nodo instanceof Parent parent) {
            for (Node hijo : parent.getChildrenUnmodifiable()) {
                aplicarTemaANodos(hijo, tema);
            }
        }
    }

    private static boolean esPanelConFondo(Region region) {
        if (region instanceof Control) {
            return false;
        }

        String estilo = region.getStyle();
        return estilo.contains("-fx-background-color: white")
                || estilo.contains("-fx-background-color: #e2f1e6")
                || estilo.contains("-fx-background-radius")
                || estilo.contains("-fx-border-color: #e0e6ef")
                || estilo.contains("-fx-border-color: #e3e8ef");
    }

    private static boolean esBotonTransparente(Button boton) {
        return boton.getStyle().contains("-fx-background-color: transparent");
    }

    private static String estiloPanel(boolean oscuro) {
        if (oscuro) {
            return "-fx-background-color: #111827;"
                    + "-fx-border-color: #334155;"
                    + "-fx-text-fill: #e5e7eb;";
        }

        return "-fx-background-color: white;"
                + "-fx-border-color: #e0e6ef;"
                + "-fx-text-fill: #111827;";
    }

    private static String estiloCampo(boolean oscuro) {
        if (oscuro) {
            return "-fx-background-color: #0f172a;"
                    + "-fx-control-inner-background: #0f172a;"
                    + "-fx-text-fill: #f8fafc;"
                    + "-fx-prompt-text-fill: #94a3b8;"
                    + "-fx-border-color: #334155;";
        }

        return "-fx-background-color: white;"
                + "-fx-control-inner-background: white;"
                + "-fx-text-fill: #111827;"
                + "-fx-prompt-text-fill: #98a2b3;"
                + "-fx-border-color: #d7deea;";
    }

    private static String estiloTabla(boolean oscuro) {
        if (oscuro) {
            return "-fx-background-color: #0f172a;"
                    + "-fx-control-inner-background: #0f172a;"
                    + "-fx-table-cell-border-color: #1f2937;"
                    + "-fx-border-color: #334155;";
        }

        return "-fx-background-color: white;"
                + "-fx-control-inner-background: white;"
                + "-fx-table-cell-border-color: #e5e7eb;"
                + "-fx-border-color: #d7deea;";
    }

    private static String textoLabel(Node nodo, boolean oscuro) {
        if ("labelIniciales".equals(nodo.getId())) {
            if (oscuro) {
                return "-fx-text-fill: #ffffff;";
            } else {
                return "-fx-text-fill: #0b63ce;";
            }
        }

        if (oscuro) {
            return "-fx-text-fill: #f8fafc;";
        } else {
            return "-fx-text-fill: #111827;";
        }
    }

    private static String textoBoton(boolean oscuro) {
        if (oscuro) {
            return "-fx-text-fill: #cbd5e1;";
        } else {
            return "-fx-text-fill: #111827;";
        }
    }

    private static String estiloBoton(Button boton, boolean oscuro) {
        if (!oscuro) {
            return "";
        }

        String estilo = boton.getStyle();

        if (estilo.contains("-fx-background-color: #0b63ce")) {
            return "";
        }

        if (estilo.contains("-fx-text-fill: #b42318")
                || estilo.contains("-fx-text-fill: #dc2626")
                || estilo.contains("-fx-text-fill: #c2410c")
                || estilo.contains("-fx-text-fill: #16a34a")) {
            return "";
        }

        if (boton.isDisabled()) {
            return "-fx-background-color: #1f2937;"
                    + "-fx-text-fill: #94a3b8;"
                    + "-fx-border-color: #334155;"
                    + "-fx-opacity: 1;";
        }

        if (estilo.contains("-fx-background-color: white")
                || estilo.contains("-fx-background-color: #eaf2ff")) {
            return "-fx-background-color: #1f2937;"
                    + "-fx-text-fill: #e5e7eb;"
                    + "-fx-border-color: #475569;"
                    + "-fx-opacity: 1;";
        }

        return "";
    }

    private static String estiloScrollPane(boolean oscuro) {
        if (oscuro) {
            return "-fx-background-color: #0f172a;"
                    + "-fx-control-inner-background: #0f172a;"
                    + "-fx-border-color: transparent;";
        }

        return "-fx-background-color: transparent;"
                + "-fx-control-inner-background: transparent;";
    }

    private static String estiloCirculo(boolean oscuro) {
        if (oscuro) {
            return "-fx-fill: #1e3a8a;";
        } else {
            return "-fx-fill: #e8f1ff;";
        }
    }
}
