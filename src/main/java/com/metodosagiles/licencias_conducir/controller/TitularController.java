package com.metodosagiles.licencias_conducir.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.metodosagiles.licencias_conducir.dto.ApiErrorResponse;
import com.metodosagiles.licencias_conducir.dto.TitularRequest;
import com.metodosagiles.licencias_conducir.dto.TitularResponse;
import com.metodosagiles.licencias_conducir.exception.DuplicateDocumentException;
import com.metodosagiles.licencias_conducir.model.Titular;
import com.metodosagiles.licencias_conducir.services.TitularAltaOrquestador;

@RestController
@RequestMapping("/api/titulares")
public class TitularController {

    private final TitularAltaOrquestador titularAltaOrquestador;

    public TitularController(TitularAltaOrquestador titularAltaOrquestador) {
        this.titularAltaOrquestador = titularAltaOrquestador;
    }

    @PostMapping
    public ResponseEntity<?> crearTitular(
            @RequestHeader(value = "X-Admin-User", required = false) String adminUser,
            @RequestBody TitularRequest request
    ) {
        try {
            Titular titular = mapToEntity(request);
            Titular saved = titularAltaOrquestador.crearTitular(titular, adminUser);
            return ResponseEntity.status(HttpStatus.CREATED).body(TitularResponse.fromEntity(saved));
        } catch (DuplicateDocumentException ex) {
            ApiErrorResponse error = new ApiErrorResponse("DOCUMENT_DUPLICATE", ex.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
        }
    }

    private Titular mapToEntity(TitularRequest request) {
        Titular titular = new Titular();
        titular.setTipoDocumento(request.getTipoDocumento());
        titular.setNumeroDocumento(request.getNumeroDocumento());
        titular.setApellido(request.getApellido());
        titular.setNombre(request.getNombre());
        titular.setFechaNacimiento(request.getFechaNacimiento());
        titular.setDireccion(request.getDireccion());
        titular.setGrupoSanguineo(request.getGrupoSanguineo());
        titular.setFactorRh(request.getFactorRh());
        titular.setDonanteOrganos(request.isDonanteOrganos());
        titular.setClasesSolicitadas(request.getClasesSolicitadas());
        return titular;
    }
<<<<<<< Updated upstream
=======

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'INSPECTOR')")
    public ResponseEntity<?> buscarTitular(
            @RequestParam String numeroDocumento,
            @RequestParam String tipoDocumento) {
        try {
            return ResponseEntity.ok(titularService.findByTipoDocumentoAndNumeroDocumento(tipoDocumento, numeroDocumento));
        } catch (EntityNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
        }
    }
>>>>>>> Stashed changes
}
