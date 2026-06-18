package com.nutriallin.modelo;


public class Consulta {

    private int id;
    private int pacienteId;
    private String fecha;
    private String motivo;
    private double peso;
    private String desayuno;
    private String mediaManana;
    private String comida;
    private String merienda;
    private String cena;
    private String snacks;
    private String agua;
    private String actividadFisica;
    private String hambreAnsiedad;
    private String digestion;
    private String sueno;
    private String objetivo;
    private String adherencia;
    private String observaciones;
    private String recomendaciones;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPacienteId() {
        return pacienteId;
    }

    public void setPacienteId(int pacienteId) {
        this.pacienteId = pacienteId;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        this.peso = peso;
    }

    public String getDesayuno() {
        return desayuno;
    }

    public void setDesayuno(String desayuno) {
        this.desayuno = desayuno;
    }

    public String getMediaManana() {
        return mediaManana;
    }

    public void setMediaManana(String mediaManana) {
        this.mediaManana = mediaManana;
    }

    public String getComida() {
        return comida;
    }

    public void setComida(String comida) {
        this.comida = comida;
    }

    public String getMerienda() {
        return merienda;
    }

    public void setMerienda(String merienda) {
        this.merienda = merienda;
    }

    public String getCena() {
        return cena;
    }

    public void setCena(String cena) {
        this.cena = cena;
    }

    public String getSnacks() {
        return snacks;
    }

    public void setSnacks(String snacks) {
        this.snacks = snacks;
    }

    public String getAgua() {
        return agua;
    }

    public void setAgua(String agua) {
        this.agua = agua;
    }

    public String getActividadFisica() {
        return actividadFisica;
    }

    public void setActividadFisica(String actividadFisica) {
        this.actividadFisica = actividadFisica;
    }

    public String getHambreAnsiedad() {
        return hambreAnsiedad;
    }

    public void setHambreAnsiedad(String hambreAnsiedad) {
        this.hambreAnsiedad = hambreAnsiedad;
    }

    public String getDigestion() {
        return digestion;
    }

    public void setDigestion(String digestion) {
        this.digestion = digestion;
    }

    public String getSueno() {
        return sueno;
    }

    public void setSueno(String sueno) {
        this.sueno = sueno;
    }

    public String getObjetivo() {
        return objetivo;
    }

    public void setObjetivo(String objetivo) {
        this.objetivo = objetivo;
    }

    public String getAdherencia() {
        return adherencia;
    }

    public void setAdherencia(String adherencia) {
        this.adherencia = adherencia;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public String getRecomendaciones() {
        return recomendaciones;
    }

    public void setRecomendaciones(String recomendaciones) {
        this.recomendaciones = recomendaciones;
    }

    public String getPesoTexto() {
        if (peso == 0) {
            return "-";
        } else {
            return String.format("%.2f", peso);
        }
    }

    public String getNotasResumen() {
        if (observaciones != null && !observaciones.isBlank()) {
            return observaciones;
        }

        if (objetivo != null && !objetivo.isBlank()) {
            return objetivo;
        }

        return "-";
    }
}
