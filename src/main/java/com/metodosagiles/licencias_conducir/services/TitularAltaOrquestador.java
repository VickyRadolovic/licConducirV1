package com.metodosagiles.licencias_conducir.services;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.metodosagiles.licencias_conducir.model.Titular;

@Service
public class TitularAltaOrquestador {

    private final ITitularService titularService;

    public TitularAltaOrquestador(ITitularService titularService) {
        this.titularService = titularService;
    }

    public Titular crearTitular(Titular titular, String adminUser) {
        titular.setAdminUser(adminUser != null && !adminUser.isBlank() ? adminUser : "system");
        titular.setTransactionDate(LocalDateTime.now());
        return titularService.saveTitular(titular);
    }
}
