package com.metodosagiles.licencias_conducir.services;

import java.time.LocalDate;
import java.time.Period;

import org.springframework.stereotype.Service;

import com.metodosagiles.licencias_conducir.exception.DuplicateDocumentException;
import com.metodosagiles.licencias_conducir.model.Titular;
import com.metodosagiles.licencias_conducir.repository.TitularRepository;

import jakarta.persistence.EntityNotFoundException;

import java.util.Optional;

@Service
public class TitularServiceImpl implements ITitularService {

    private final TitularRepository titularRepository;

    public TitularServiceImpl(TitularRepository titularRepository) {
        this.titularRepository = titularRepository;
    }

    @Override
    public Titular saveTitular(Titular titular) {
        if (isUnderage(titular)) {
            throw new IllegalArgumentException("Titular must be at least 17 years old.");
        }
        if (existsByTipoDocumentoAndNumeroDocumento(titular.getTipoDocumento(), titular.getNumeroDocumento())) {
            throw new DuplicateDocumentException("Documento duplicado: el titular ya existe con el tipo y número de documento proporcionados.");
        }
        return titularRepository.save(titular);
    }

    @Override
    public boolean isUnderage(Titular titular) {
        if (titular.getFechaNacimiento() == null) {
            throw new IllegalArgumentException("Fecha de nacimiento cannot be null.");
        }
        return Period.between(titular.getFechaNacimiento(), LocalDate.now()).getYears() < 17;
    }

    @Override
    public boolean existsByTipoDocumentoAndNumeroDocumento(String tipoDocumento, String numeroDocumento) {
        return titularRepository.findByTipoDocumentoAndNumeroDocumento(tipoDocumento, numeroDocumento).isPresent();
    }
    
    @Override
    public Titular findByTipoDocumentoAndNumeroDocumento(String tipoDocumento, String numeroDocumento) {
        return titularRepository.findByTipoDocumentoAndNumeroDocumento(tipoDocumento, numeroDocumento).orElseThrow(
                () -> new EntityNotFoundException("No existe el titular con " + tipoDocumento + ":" + numeroDocumento)
        );
    }
}
