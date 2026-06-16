package com.metodosagiles.licencias_conducir.repository;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.metodosagiles.licencias_conducir.model.Liquidacion;

public interface LiquidacionRepository
        extends JpaRepository<Liquidacion, Long> {

    Optional<Liquidacion> findByLicenciaId(Long licenciaId);
}