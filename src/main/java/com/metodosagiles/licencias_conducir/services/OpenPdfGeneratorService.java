package com.metodosagiles.licencias_conducir.services;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

import org.springframework.stereotype.Service;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.Barcode128;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.metodosagiles.licencias_conducir.dto.ComprobantePagoDTO;
import com.metodosagiles.licencias_conducir.dto.LicenciaPdfDTO;

@Service
public class OpenPdfGeneratorService implements PdfGeneratorService {

    @Override
    public byte[] generarLicencia(LicenciaPdfDTO licencia) {

        try {

            ByteArrayOutputStream out = new ByteArrayOutputStream();

            Rectangle cardSize = new Rectangle(500, 315);

            try (Document document = new Document(cardSize, 0, 0, 0, 0)) {
                PdfWriter writer = PdfWriter.getInstance(document, out);
                
                document.open();
                
                PdfContentByte canvas = writer.getDirectContent();
                
                agregarFrente(document, canvas, licencia);
                
                document.newPage();
                
                agregarReverso(document, canvas, licencia);
            }

            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Error generando licencia", e);
        }
    }

    private void agregarFrente(
        Document document,
        PdfContentByte canvas,
        LicenciaPdfDTO licencia) throws Exception {

    InputStream fondoStream =
            getClass().getResourceAsStream(
                    "/templates/LicenciaDeConducirFrente.jpg");

    Image fondo =
            Image.getInstance(
                    fondoStream.readAllBytes());

    fondo.scaleAbsolute(
            document.getPageSize().getWidth(),
            document.getPageSize().getHeight());

    fondo.setAbsolutePosition(
            0,
            0);

    canvas.addImage(fondo);

    Font nombreFont =
            new Font(
                    Font.HELVETICA,
                    14,
                    Font.BOLD);

    Font normal =
            new Font(
                    Font.HELVETICA,
                    9,
                    Font.NORMAL);

    ColumnText.showTextAligned(
            canvas,
            Element.ALIGN_LEFT,
            new Phrase(
                    licencia.getNombreCompleto(),
                    nombreFont),
            155,
            220,
            0);

    ColumnText.showTextAligned(
            canvas,
            Element.ALIGN_LEFT,
            new Phrase(
                    "DNI:"+licencia.getDocumento(),
                    normal),
            155,
            190,
            0);

    ColumnText.showTextAligned(
            canvas,
            Element.ALIGN_LEFT,
            new Phrase(
                    "Clase de Licencia: " + licencia.getClaseLicencia(),
                    normal),
            155,
            160,
            0);

    ColumnText.showTextAligned(
            canvas,
            Element.ALIGN_LEFT,
            new Phrase(
                    "Fecha Vencimiento:" +String.valueOf(
                            licencia.getFechaVencimiento()),
                    normal),
            155,
            130,
            0);


}
private void agregarReverso(
        Document document,
        PdfContentByte canvas,
        LicenciaPdfDTO licencia) throws Exception {

    InputStream fondoStream =
            getClass().getResourceAsStream(
                    "/templates/licenciaDeConducirReverso.jpg");

    Image fondo =
            Image.getInstance(
                    fondoStream.readAllBytes());

    fondo.scaleAbsolute(
            document.getPageSize().getWidth(),
            document.getPageSize().getHeight());

    fondo.setAbsolutePosition(
            0,
            0);

    canvas.addImage(fondo);

    Font normal =
            new Font(
                    Font.HELVETICA,
                    9,
                    Font.NORMAL);

    Font bold =
            new Font(
                    Font.HELVETICA,
                    10,
                    Font.BOLD);

    String observaciones =
            licencia.getObservaciones() == null
                    ? "Sin observaciones"
                    : licencia.getObservaciones();

    String grupo =
            (licencia.getGrupoSanguineo() == null
                    ? ""
                    : licencia.getGrupoSanguineo())
            + " "
            + (licencia.getFactorRh() == null
                    ? ""
                    : licencia.getFactorRh());

    String donante =
            Boolean.TRUE.equals(
                    licencia.getDonante())
                    ? "SI"
                    : "NO";

    // Observaciones
    ColumnText.showTextAligned(
            canvas,
            Element.ALIGN_LEFT,
            new Phrase(
                    "Observaciones: " + observaciones,
                    normal),
            75,
            165,
            0);

    // Datos médicos
    ColumnText.showTextAligned(
            canvas,
            Element.ALIGN_LEFT,
            new Phrase(
                    "Grupo sanguíneo: " + grupo,
                    normal),
            75,
            145,
            0);

    ColumnText.showTextAligned(
            canvas,
            Element.ALIGN_LEFT,
            new Phrase(
                    "Donante: " + donante,
                    normal),
            75,
            125,
            0);

    // Código de barras
    Barcode128 barcode = new Barcode128();

    barcode.setCode(
            String.valueOf(
                    licencia.getDocumento()));

    barcode.setBarHeight(35);

    barcode.setX(1.2f);

    Image codigoBarras =
            barcode.createImageWithBarcode(
                    canvas,
                    null,
                    null);

    codigoBarras.scalePercent(180);

    codigoBarras.setAbsolutePosition(
            180,
            20);

    canvas.addImage(codigoBarras);

}
    @Override
public byte[] generarComprobante(
        ComprobantePagoDTO comprobante) {

    try {

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        Document document = new Document(
                PageSize.A4,
                40,
                40,
                40,
                40);

        PdfWriter writer =
                PdfWriter.getInstance(
                        document,
                        out);

        document.open();

        Font titulo =
                new Font(
                        Font.HELVETICA,
                        18,
                        Font.BOLD);

        Font subtitulo =
                new Font(
                        Font.HELVETICA,
                        11,
                        Font.BOLD);

        Font normal =
                new Font(
                        Font.HELVETICA,
                        10);

        Font totalFont =
                new Font(
                        Font.HELVETICA,
                        14,
                        Font.BOLD);

        Paragraph encabezado =
                new Paragraph(
                        "COMPROBANTE DE PAGO",
                        titulo);

        encabezado.setAlignment(
                Element.ALIGN_CENTER);

        document.add(encabezado);

        Paragraph organismo =
                new Paragraph(
                        "Sistema de Emisión de Licencias de Conducir",
                        normal);

        organismo.setAlignment(
                Element.ALIGN_CENTER);

        document.add(organismo);

        document.add(new Paragraph(" "));

        PdfPTable datos =
                new PdfPTable(2);

        datos.setWidthPercentage(100);

        datos.addCell("Titular");
        datos.addCell(comprobante.getTitular());

        datos.addCell("Documento");
        datos.addCell(comprobante.getDocumento());

        datos.addCell("CategorÃ­as");
        datos.addCell(comprobante.getCategorias());

        datos.addCell("Fecha");
        datos.addCell(
                java.time.LocalDate.now().toString());

        datos.addCell("N° Comprobante");
        datos.addCell(
                "COMP-" + System.currentTimeMillis());

        document.add(datos);

        document.add(new Paragraph(" "));

        PdfPTable detalle =
                new PdfPTable(2);

        detalle.setWidthPercentage(100);

        PdfPCell conceptoHeader =
                new PdfPCell(
                        new Phrase(
                                "CONCEPTO",
                                subtitulo));

        PdfPCell importeHeader =
                new PdfPCell(
                        new Phrase(
                                "IMPORTE",
                                subtitulo));

        detalle.addCell(conceptoHeader);
        detalle.addCell(importeHeader);

        detalle.addCell(
                "Canon Licencia de Conducir ("
                        + comprobante.getCategorias()
                        + ")");

        detalle.addCell(
                "$ " + comprobante.getCanon());

        detalle.addCell(
                "Gastos Administrativos");

        detalle.addCell(
                "$ " + comprobante.getGastosAdministrativos());

        document.add(detalle);

        document.add(new Paragraph(" "));

        Paragraph total =
                new Paragraph(
                        "TOTAL ABONADO: $ "
                                + comprobante.getTotal(),
                        totalFont);

        total.setAlignment(
                Element.ALIGN_RIGHT);

        document.add(total);

        document.add(new Paragraph(" "));
        document.add(new Paragraph(" "));
        document.add(new Paragraph(" "));

        Paragraph observacion =
                new Paragraph(
                        "Comprobante válido como constancia de pago.",
                        normal);

        observacion.setAlignment(
                Element.ALIGN_CENTER);

        document.add(observacion);

        Barcode128 barcode =
                new Barcode128();

        barcode.setCode(
                comprobante.getDocumento()
                        + "-"
                        + System.currentTimeMillis());

        Image codigo =
                barcode.createImageWithBarcode(
                        writer.getDirectContent(),
                        null,
                        null);

        codigo.scalePercent(120);

        codigo.setAlignment(
                Element.ALIGN_CENTER);

        document.add(new Paragraph(" "));
        document.add(codigo);

        document.close();

        return out.toByteArray();

    } catch (Exception e) {

        throw new RuntimeException(
                "Error generando comprobante",
                e);
    }
}
}
