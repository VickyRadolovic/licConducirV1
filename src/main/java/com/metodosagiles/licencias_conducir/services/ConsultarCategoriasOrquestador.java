package com.metodosagiles.licencias_conducir.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.metodosagiles.licencias_conducir.model.Licencia;
import com.metodosagiles.licencias_conducir.model.TipoDocumento;
import com.metodosagiles.licencias_conducir.model.Titular;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class ConsultarCategoriasOrquestador {
    private final LicenciaServiceImpl licenciaService;
    private final TitularServiceImpl titularService;

    public List<String> obtenerCategoriasHabilitadas(String numeroDocumento, String tipoDocumento) {
        // Convertir el String tipoDocumento a enum
        TipoDocumento tipo = TipoDocumento.valueOf(tipoDocumento);
        
        // Buscar el titular y lanzar excepción si no existe
        Titular titular = titularService.findByTipoDocumentoAndNumeroDocumento(tipoDocumento, numeroDocumento);
        
        Licencia licenciaAux = new Licencia();
        licenciaAux.setTitular(titular);
        return licenciaService.obtenerCategoriasHabilitadas(licenciaAux);
    }
}
