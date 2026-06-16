package com.metodosagiles.licencias_conducir.dto;


public class ComprobantePagoDTO {

    private String titular;
    private String documento;
    private String categorias;

    private Double canon;
    private Double gastosAdministrativos = 8.0;

    public Double getTotal() {
        return canon + gastosAdministrativos;
    }

    public String getTitular() {
        return titular;
    }

    public void setTitular(String titular) {
        this.titular = titular;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getCategorias() {
        return categorias;
    }

    public void setCategorias(String categorias) {
        this.categorias = categorias;
    }

    public Double getCanon() {
        return canon;
    }

    public void setCanon(Double canon) {
        this.canon = canon;
    }

    public Double getGastosAdministrativos() {
        return gastosAdministrativos;
    }

    public void setGastosAdministrativos(Double gastosAdministrativos) {
        this.gastosAdministrativos = gastosAdministrativos;
    }
    
}
