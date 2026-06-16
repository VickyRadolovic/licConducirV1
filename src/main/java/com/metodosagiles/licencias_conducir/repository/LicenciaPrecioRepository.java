package com.metodosagiles.licencias_conducir.repository;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.metodosagiles.licencias_conducir.model.LicenciaPrecio;

public interface LicenciaPrecioRepository extends JpaRepository<LicenciaPrecio, Long> {
    // Spring Boot creará la consulta automáticamente gracias al nombre del método
    Optional<LicenciaPrecio> findByClaseAndVigenciaAnios(String clase, Integer vigenciaAnios);
}