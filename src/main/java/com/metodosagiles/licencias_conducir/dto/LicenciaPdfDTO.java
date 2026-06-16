package com.metodosagiles.licencias_conducir.dto;


import java.time.LocalDate;

public class LicenciaPdfDTO {

    private String nombreCompleto;
    private String documento;
    private String direccion;
    private String grupoSanguineo;
    private String factorRh;
    private Boolean donante;
    private String claseLicencia;
    private String observaciones;
    private LocalDate fechaVencimiento;
    public String getNombreCompleto() {
        return nombreCompleto;
    }
    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }
    public String getDocumento() {
        return documento;
    }
    public void setDocumento(String documento) {
        this.documento = documento;
    }
    public String getDireccion() {
        return direccion;
    }
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }
    public String getGrupoSanguineo() {
        return grupoSanguineo;
    }
    public void setGrupoSanguineo(String grupoSanguineo) {
        this.grupoSanguineo = grupoSanguineo;
    }
    public String getFactorRh() {
        return factorRh;
    }
    public void setFactorRh(String factorRh) {
        this.factorRh = factorRh;
    }
    public Boolean getDonante() {
        return donante;
    }
    public void setDonante(Boolean donante) {
        this.donante = donante;
    }
    public String getClaseLicencia() {
        return claseLicencia;
    }
    public void setClaseLicencia(String claseLicencia) {
        this.claseLicencia = claseLicencia;
    }
    public String getObservaciones() {
        return observaciones;
    }
    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }
    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    
}
