package com.metodosagiles.licencias_conducir.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

import com.metodosagiles.licencias_conducir.model.Titular;

public class TitularResponse {
    private Long id;
    private String tipoDocumento;
    private String numeroDocumento;
    private String apellido;
    private String nombre;
    private LocalDate fechaNacimiento;
    private String direccion;
    private String grupoSanguineo;
    private String factorRh;
    private boolean donanteOrganos;
    private Set<String> clasesSolicitadas;
    private String adminUser;
    private LocalDateTime transactionDate;

    public TitularResponse() {
    }

    public static TitularResponse fromEntity(Titular titular) {
        TitularResponse response = new TitularResponse();
        response.setId(titular.getId());
        response.setTipoDocumento(titular.getTipoDocumento());
        response.setNumeroDocumento(titular.getNumeroDocumento());
        response.setApellido(titular.getApellido());
        response.setNombre(titular.getNombre());
        response.setFechaNacimiento(titular.getFechaNacimiento());
        response.setDireccion(titular.getDireccion());
        response.setGrupoSanguineo(titular.getGrupoSanguineo());
        response.setFactorRh(titular.getFactorRh());
        response.setDonanteOrganos(titular.isDonanteOrganos());
        response.setClasesSolicitadas(titular.getClasesSolicitadas());
        response.setAdminUser(titular.getAdminUser());
        response.setTransactionDate(titular.getTransactionDate());
        return response;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTipoDocumento() {
        return tipoDocumento;
    }

    public void setTipoDocumento(String tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public void setNumeroDocumento(String numeroDocumento) {
        this.numeroDocumento = numeroDocumento;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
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

    public boolean isDonanteOrganos() {
        return donanteOrganos;
    }

    public void setDonanteOrganos(boolean donanteOrganos) {
        this.donanteOrganos = donanteOrganos;
    }

    public Set<String> getClasesSolicitadas() {
        return clasesSolicitadas;
    }

    public void setClasesSolicitadas(Set<String> clasesSolicitadas) {
        this.clasesSolicitadas = clasesSolicitadas;
    }

    public String getAdminUser() {
        return adminUser;
    }

    public void setAdminUser(String adminUser) {
        this.adminUser = adminUser;
    }

    public LocalDateTime getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDateTime transactionDate) {
        this.transactionDate = transactionDate;
    }
}
