package com.metodosagiles.licencias_conducir.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.metodosagiles.licencias_conducir.model.Licencia;

public interface LicenciaRepository extends JpaRepository<Licencia, Long> {
    @Query("SELECT CASE WHEN COUNT(l) > 0 THEN true ELSE false END " +
            "FROM Licencia l " +
            "JOIN l.categoria categoria " +
            "WHERE l.titular.id = :titularId " +
            "AND UPPER(categoria) LIKE 'B%' " +
            "AND l.fechaEmision <= :fechaLimite")
    boolean tieneExperienciaConLicenciaB(@Param("titularId") Long titularId,
            @Param("fechaLimite") LocalDate fechaLimite);

    List<Licencia> findByTitularId(Long titularId);
}
