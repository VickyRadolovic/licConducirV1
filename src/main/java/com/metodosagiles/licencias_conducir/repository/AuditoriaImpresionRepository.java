package com.metodosagiles.licencias_conducir.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.metodosagiles.licencias_conducir.model.AuditoriaImpresion;

public interface AuditoriaImpresionRepository
        extends JpaRepository<AuditoriaImpresion, Long> {
}
