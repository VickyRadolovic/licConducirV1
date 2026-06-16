package com.metodosagiles.licencias_conducir.dto;

public class LoginRequest {
    private String numeroDocumento;
    private String password;

    public LoginRequest() {
    }

    public LoginRequest(String numeroDocumento, String password) {
        this.numeroDocumento = numeroDocumento;
        this.password = password;
    }

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public void setNumeroDocumento(String numeroDocumento) {
        this.numeroDocumento = numeroDocumento;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
