package com.metodosagiles.licencias_conducir.services;

import com.metodosagiles.licencias_conducir.model.Titular;

public interface ITitularService {
    Titular saveTitular(Titular titular);
    boolean isUnderage(Titular titular);
    boolean existsByTipoDocumentoAndNumeroDocumento(String tipoDocumento, String numeroDocumento);
    Titular findByTipoDocumentoAndNumeroDocumento(String tipoDocumento, String numeroDocumento);
}
