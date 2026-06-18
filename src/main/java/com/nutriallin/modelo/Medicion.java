package com.nutriallin.modelo;


public class Medicion {

    private int id;
    private int pacienteId;
    private String fecha;
    private int semana;

    private double peso;
    private double imc;
    private double masaMagra;
    private double masaGrasa;

    private double circunferenciaCintura;
    private double circunferenciaCadera;
    private double circunferenciaMuslo;
    private double circunferenciaPierna;

    private double pliegueBiceps;
    private double pliegueTriceps;
    private double pliegueSubescapular;
    private double pliegueSuprailiaco;

    private double kcalConsumir;

    public Medicion() {
    }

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

    public int getSemana() {
        return semana;
    }

    public void setSemana(int semana) {
        this.semana = semana;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        this.peso = peso;
    }

    public double getImc() {
        return imc;
    }

    public void setImc(double imc) {
        this.imc = imc;
    }

    public double getMasaMagra() {
        return masaMagra;
    }

    public void setMasaMagra(double masaMagra) {
        this.masaMagra = masaMagra;
    }

    public double getMasaGrasa() {
        return masaGrasa;
    }

    public void setMasaGrasa(double masaGrasa) {
        this.masaGrasa = masaGrasa;
    }

    public double getCircunferenciaCintura() {
        return circunferenciaCintura;
    }

    public void setCircunferenciaCintura(double circunferenciaCintura) {
        this.circunferenciaCintura = circunferenciaCintura;
    }

    public double getCircunferenciaCadera() {
        return circunferenciaCadera;
    }

    public void setCircunferenciaCadera(double circunferenciaCadera) {
        this.circunferenciaCadera = circunferenciaCadera;
    }

    public double getCircunferenciaMuslo() {
        return circunferenciaMuslo;
    }

    public void setCircunferenciaMuslo(double circunferenciaMuslo) {
        this.circunferenciaMuslo = circunferenciaMuslo;
    }

    public double getCircunferenciaPierna() {
        return circunferenciaPierna;
    }

    public void setCircunferenciaPierna(double circunferenciaPierna) {
        this.circunferenciaPierna = circunferenciaPierna;
    }

    public double getPliegueBiceps() {
        return pliegueBiceps;
    }

    public void setPliegueBiceps(double pliegueBiceps) {
        this.pliegueBiceps = pliegueBiceps;
    }

    public double getPliegueTriceps() {
        return pliegueTriceps;
    }

    public void setPliegueTriceps(double pliegueTriceps) {
        this.pliegueTriceps = pliegueTriceps;
    }

    public double getPliegueSubescapular() {
        return pliegueSubescapular;
    }

    public void setPliegueSubescapular(double pliegueSubescapular) {
        this.pliegueSubescapular = pliegueSubescapular;
    }

    public double getPliegueSuprailiaco() {
        return pliegueSuprailiaco;
    }

    public void setPliegueSuprailiaco(double pliegueSuprailiaco) {
        this.pliegueSuprailiaco = pliegueSuprailiaco;
    }

    public double getKcalConsumir() {
        return kcalConsumir;
    }

    public void setKcalConsumir(double kcalConsumir) {
        this.kcalConsumir = kcalConsumir;
    }
}
