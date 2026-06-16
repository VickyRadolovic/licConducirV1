package com.metodosagiles.licencias_conducir.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.metodosagiles.licencias_conducir.model.TipoDocumento;
import com.metodosagiles.licencias_conducir.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

        Optional<Usuario> findByNumeroDocumento(String numeroDocumento);

        boolean existsByNumeroDocumento(String numeroDocumento);

        boolean existsByTipoDocumentoAndNumeroDocumento(
                        TipoDocumento tipoDocumento,
                        String numeroDocumento);
}
