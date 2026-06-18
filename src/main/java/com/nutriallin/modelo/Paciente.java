package com.nutriallin.modelo;

public class Paciente {

    private int id;
    private int usuarioId;
    private String nombre;
    private String apellidos;
    private String fechaNacimiento;
    private String dni;
    private String estadoCivil;
    private String nacionalidad;
    private String direccion;
    private String codigoPostal;
    private String telefono;
    private String correo;
    private double talla;
    private double pesoInicial;
    private double imcInicial;
    private double imcIdeal;
    private double pesoIdeal;
    private double masaMagra;
    private double masaGrasa;
    private String patologias;
    private String medicacion;
    private String antecedentesFamiliares;
    private String fumador;
    private String frecuenciaFumador;
    private String alergiasIntolerancias;
    private String actividadFisica;
    private String frecuenciaConsumoAlimentos;
    private String ultimaConsulta;

    public Paciente() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(int usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(String fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getEstadoCivil() {
        return estadoCivil;
    }

    public void setEstadoCivil(String estadoCivil) {
        this.estadoCivil = estadoCivil;
    }

    public String getNacionalidad() {
        return nacionalidad;
    }

    public void setNacionalidad(String nacionalidad) {
        this.nacionalidad = nacionalidad;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getCodigoPostal() {
        return codigoPostal;
    }

    public void setCodigoPostal(String codigoPostal) {
        this.codigoPostal = codigoPostal;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public double getTalla() {
        return talla;
    }

    public void setTalla(double talla) {
        this.talla = talla;
    }

    public double getPesoInicial() {
        return pesoInicial;
    }

    public void setPesoInicial(double pesoInicial) {
        this.pesoInicial = pesoInicial;
    }

    public double getImcInicial() {
        return imcInicial;
    }

    public void setImcInicial(double imcInicial) {
        this.imcInicial = imcInicial;
    }

    public double getImcIdeal() {
        return imcIdeal;
    }

    public void setImcIdeal(double imcIdeal) {
        this.imcIdeal = imcIdeal;
    }

    public double getPesoIdeal() {
        return pesoIdeal;
    }

    public void setPesoIdeal(double pesoIdeal) {
        this.pesoIdeal = pesoIdeal;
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

    public String getPatologias() {
        return patologias;
    }

    public void setPatologias(String patologias) {
        this.patologias = patologias;
    }

    public String getMedicacion() {
        return medicacion;
    }

    public void setMedicacion(String medicacion) {
        this.medicacion = medicacion;
    }

    public String getAntecedentesFamiliares() {
        return antecedentesFamiliares;
    }

    public void setAntecedentesFamiliares(String antecedentesFamiliares) {
        this.antecedentesFamiliares = antecedentesFamiliares;
    }

    public String getFumador() {
        return fumador;
    }

    public void setFumador(String fumador) {
        this.fumador = fumador;
    }

    public String getFrecuenciaFumador() {
        return frecuenciaFumador;
    }

    public void setFrecuenciaFumador(String frecuenciaFumador) {
        this.frecuenciaFumador = frecuenciaFumador;
    }

    public String getAlergiasIntolerancias() {
        return alergiasIntolerancias;
    }

    public void setAlergiasIntolerancias(String alergiasIntolerancias) {
        this.alergiasIntolerancias = alergiasIntolerancias;
    }

    public String getActividadFisica() {
        return actividadFisica;
    }

    public void setActividadFisica(String actividadFisica) {
        this.actividadFisica = actividadFisica;
    }

    public String getFrecuenciaConsumoAlimentos() {
        return frecuenciaConsumoAlimentos;
    }

    public void setFrecuenciaConsumoAlimentos(String frecuenciaConsumoAlimentos) {
        this.frecuenciaConsumoAlimentos = frecuenciaConsumoAlimentos;
    }

    public String getUltimaConsulta() {
        return ultimaConsulta;
    }

    public void setUltimaConsulta(String ultimaConsulta) {
        this.ultimaConsulta = ultimaConsulta;
    }

    // Este getter sirve para que al meter la fecha de nacimiento calcule la edad
    public String getEdadTexto() {

        try {

            if (fechaNacimiento == null || fechaNacimiento.isEmpty()) {
                return "-";
            }

            java.time.format.DateTimeFormatter formato = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");

            java.time.LocalDate fecha = java.time.LocalDate.parse(fechaNacimiento, formato);

            int edad = java.time.Period
                    .between(fecha, java.time.LocalDate.now())
                    .getYears();

            return edad + " a\u00f1os";

        } catch (Exception e) {
            return "-";
        }
    }

    // Devuelve un texto seguro para mostrar la ultima consulta
    public String getUltimaConsultaTexto() {
        if (ultimaConsulta == null || ultimaConsulta.isBlank()) {
            return "-";
        } else {
            return ultimaConsulta;
        }
    }

    // Junta nombre y apellidos para mostrar al paciente
    public String getNombreCompleto() {
        String nombreSeguro;
        if (nombre == null) {
            nombreSeguro = "";
        } else {
            nombreSeguro = nombre.trim();
        }

        String apellidosSeguros;
        if (apellidos == null) {
            apellidosSeguros = "";
        } else {
            apellidosSeguros = apellidos.trim();
        }

        String nombreCompleto = (nombreSeguro + " " + apellidosSeguros).trim();

        if (nombreCompleto.isEmpty()) {
            return "-";
        } else {
            return nombreCompleto;
        }
    }

}
