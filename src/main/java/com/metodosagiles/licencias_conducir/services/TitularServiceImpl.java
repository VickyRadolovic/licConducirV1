package com.metodosagiles.licencias_conducir.services;

import com.metodosagiles.licencias_conducir.model.Titular;
import com.metodosagiles.licencias_conducir.repository.TitularRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;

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
            throw new IllegalArgumentException("Titular with the given document type and number already exists.");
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
}
