package com.nutriallin.util;

import com.nutriallin.modelo.Consulta;

import java.util.List;

// Utilidades compartidas por los documentos PDF y ODT del paciente
final class DocumentacionPacienteComun {

    static final String[] dias = {
            "Lunes", "Martes", "Miercoles", "Jueves", "Viernes", "Sabado", "Domingo"
    };

    static final String[] comidas = {
            "Desayuno", "Media ma\u00f1ana", "Comida", "Merienda", "Cena"
    };

    private DocumentacionPacienteComun() {
    }

    static Consulta obtenerUltimaConsulta(List<Consulta> consultas) {
        if (consultas == null || consultas.isEmpty()) {
            return null;
        }

        return consultas.get(0);
    }

    static String textoMotivoConsulta(Consulta consulta) {
        if (consulta == null) {
            return "-";
        }

        return texto(consulta.getMotivo());
    }

    static boolean mismoTexto(String primero, String segundo) {
        if (primero == null || segundo == null) {
            return false;
        }

        return normalizar(primero).equals(normalizar(segundo));
    }

    static String normalizar(String texto) {
        return texto.trim()
                .replace("\u00e1", "a")
                .replace("\u00e9", "e")
                .replace("\u00ed", "i")
                .replace("\u00f3", "o")
                .replace("\u00fa", "u")
                .replace("\u00c1", "a")
                .replace("\u00c9", "e")
                .replace("\u00cd", "i")
                .replace("\u00d3", "o")
                .replace("\u00da", "u")
                .replace("\u00f1", "n")
                .replace("\u00d1", "n")
                .toLowerCase();
    }

    static boolean tieneTexto(String valor) {
        return valor != null && !valor.isBlank();
    }

    static String texto(String valor) {
        if (valor == null || valor.isBlank()) {
            return "-";
        }

        return valor;
    }
}
