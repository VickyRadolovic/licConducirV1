package com.metodosagiles.licencias_conducir.model;


import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria_impresiones")
public class AuditoriaImpresion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String usuarioAdministrativo;

    private LocalDateTime fechaHora;

    private String accion;

    @ManyToOne
    @JoinColumn(name = "licencia_id")
    private Licencia licencia;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsuarioAdministrativo() {
        return usuarioAdministrativo;
    }

    public void setUsuarioAdministrativo(String usuarioAdministrativo) {
        this.usuarioAdministrativo = usuarioAdministrativo;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getAccion() {
        return accion;
    }

    public void setAccion(String accion) {
        this.accion = accion;
    }

    public Licencia getLicencia() {
        return licencia;
    }

    public void setLicencia(Licencia licencia) {
        this.licencia = licencia;
    }

    
}
