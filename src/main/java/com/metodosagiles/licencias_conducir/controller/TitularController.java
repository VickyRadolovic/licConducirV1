package com.metodosagiles.licencias_conducir.controller;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.metodosagiles.licencias_conducir.dto.ApiErrorResponse;
import com.metodosagiles.licencias_conducir.dto.TitularRequest;
import com.metodosagiles.licencias_conducir.dto.TitularResponse;
import com.metodosagiles.licencias_conducir.exception.DuplicateDocumentException;
import com.metodosagiles.licencias_conducir.model.Titular;
import com.metodosagiles.licencias_conducir.services.ITitularService;
import com.metodosagiles.licencias_conducir.services.TitularAltaOrquestador;

import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;

@RestController
@AllArgsConstructor
@RequestMapping("/api/titulares")
public class TitularController {

    private final TitularAltaOrquestador titularAltaOrquestador;
    private final ITitularService titularService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'INSPECTOR')")
    public ResponseEntity<?> crearTitular(
            @RequestBody TitularRequest request,
            Principal principal) {
        try {
            Titular titular = mapToEntity(request, principal);
            Titular saved = titularAltaOrquestador.crearTitular(titular, principal.getName());
            return ResponseEntity.status(HttpStatus.CREATED).body(TitularResponse.fromEntity(saved));
        } catch (DuplicateDocumentException ex) {
            ApiErrorResponse error = new ApiErrorResponse("DOCUMENT_DUPLICATE", ex.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
        }
    }

    private Titular mapToEntity(TitularRequest request, Principal principal) {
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
        titular.setAdminUser(principal.getName());
        return titular;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'INSPECTOR')")
    public ResponseEntity<?> buscarTitular(
            @RequestParam String numeroDocumento,
            @RequestParam String tipoDocumento) {
        try {
            return ResponseEntity.status(HttpStatus.FOUND).body(titularService.findByTipoDocumentoAndNumeroDocumento(tipoDocumento, numeroDocumento));
        } catch (EntityNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
        }
    }
}
