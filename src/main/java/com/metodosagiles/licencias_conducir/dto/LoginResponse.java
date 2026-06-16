package com.metodosagiles.licencias_conducir.dto;

import com.metodosagiles.licencias_conducir.model.RolUsuario;
import com.metodosagiles.licencias_conducir.model.Usuario;

public class LoginResponse {
    private Long id;
    private String numeroDocumento;
    private String nombre;
    private String apellido;
    private RolUsuario rol;
    private String mensaje;

    public LoginResponse() {
    }

    public LoginResponse(Usuario usuario, String mensaje) {
        this.id = usuario.getId();
        this.numeroDocumento = usuario.getNumeroDocumento();
        this.nombre = usuario.getNombre();
        this.apellido = usuario.getApellido();
        this.rol = usuario.getRol();
        this.mensaje = mensaje;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public void setNumeroDocumento(String numeroDocumento) {
        this.numeroDocumento = numeroDocumento;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public RolUsuario getRol() {
        return rol;
    }

    public void setRol(RolUsuario rol) {
        this.rol = rol;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}
