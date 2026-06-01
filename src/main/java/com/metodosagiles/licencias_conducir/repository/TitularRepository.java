package com.metodosagiles.licencias_conducir.repository;

import com.metodosagiles.licencias_conducir.model.Titular;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TitularRepository extends JpaRepository<Titular, Long> {
    Optional<Titular> findByTipoDocumentoAndNumeroDocumento(String tipoDocumento, String numeroDocumento);
}
