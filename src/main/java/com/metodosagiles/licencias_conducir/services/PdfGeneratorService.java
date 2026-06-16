package com.metodosagiles.licencias_conducir.services;

import com.metodosagiles.licencias_conducir.dto.ComprobantePagoDTO;
import com.metodosagiles.licencias_conducir.dto.LicenciaPdfDTO;

public interface PdfGeneratorService {

    byte[] generarLicencia(LicenciaPdfDTO licencia);

    byte[] generarComprobante(ComprobantePagoDTO comprobante);
}