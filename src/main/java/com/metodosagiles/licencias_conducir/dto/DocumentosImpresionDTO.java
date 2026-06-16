package com.metodosagiles.licencias_conducir.dto;

public class DocumentosImpresionDTO {

    private byte[] licenciaPdf;
    private byte[] comprobantePdf;

    public DocumentosImpresionDTO(
            byte[] licenciaPdf,
            byte[] comprobantePdf) {

        this.licenciaPdf = licenciaPdf;
        this.comprobantePdf = comprobantePdf;
    }

    public byte[] getLicenciaPdf() {
        return licenciaPdf;
    }

    public byte[] getComprobantePdf() {
        return comprobantePdf;
    }
}