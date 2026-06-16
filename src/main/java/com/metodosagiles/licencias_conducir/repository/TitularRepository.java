package com.metodosagiles.licencias_conducir.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.metodosagiles.licencias_conducir.model.Titular;


public interface TitularRepository extends JpaRepository<Titular, Long> {
    Optional<Titular> findByTipoDocumentoAndNumeroDocumento(String tipoDocumento, String numeroDocumento);
}
