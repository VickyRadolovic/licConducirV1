package com.metodosagiles.licencias_conducir.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.metodosagiles.licencias_conducir.dto.DocumentosImpresionDTO;
import com.metodosagiles.licencias_conducir.dto.LicenciaRequest;
import com.metodosagiles.licencias_conducir.exception.NoCumpleParaLicenciaException;
import com.metodosagiles.licencias_conducir.model.Licencia;
import com.metodosagiles.licencias_conducir.services.ConsultarCategoriasOrquestador;
import com.metodosagiles.licencias_conducir.services.EmitirLicenciaOrquestador;
import com.metodosagiles.licencias_conducir.services.ImpresionLicenciaService;

import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;

@RestController
@AllArgsConstructor
@RequestMapping("/api/licencias")
public class LicenciaController {

        private final ImpresionLicenciaService impresionLicenciaService;
        private final EmitirLicenciaOrquestador emitirLicenciaOrquestador;
        private final ConsultarCategoriasOrquestador consultarCategoriasOrquestador;

        @GetMapping("/{id}/imprimir")
        @PreAuthorize("hasAnyRole('ADMIN', 'INSPECTOR')")
        public ResponseEntity<byte[]> imprimirLicencia(
                @PathVariable Long id,
                Principal principal) {

                DocumentosImpresionDTO documentos =
                        impresionLicenciaService.imprimirLicencia(
                                id,
                                principal.getName());

                HttpHeaders headers = new HttpHeaders();

                headers.setContentType(MediaType.APPLICATION_PDF);

                headers.setContentDisposition(
                        ContentDisposition.inline()
                                .filename("licencia.pdf")
                                .build());

                return ResponseEntity.ok()
                        .headers(headers)
                        .body(documentos.getLicenciaPdf());
        }

        @GetMapping("/{id}/comprobante")
        @PreAuthorize("hasAnyRole('ADMIN', 'INSPECTOR')")
        public ResponseEntity<byte[]> imprimirComprobante(
                        @PathVariable Long id,
                        Principal principal) {

                DocumentosImpresionDTO documentos =
                        impresionLicenciaService.imprimirLicencia(
                                id,
                                principal.getName());

                HttpHeaders headers = new HttpHeaders();

                headers.setContentType(MediaType.APPLICATION_PDF);

                headers.setContentDisposition(
                        ContentDisposition.inline()
                                .filename("comprobante.pdf")
                                .build());

                return ResponseEntity.ok()
                        .headers(headers)
                        .body(documentos.getComprobantePdf());
        }

        @GetMapping("/categoriasHabilitadas")
        @PreAuthorize("hasAnyRole('ADMIN', 'INSPECTOR')")
        public ResponseEntity<List<String>> categoriasHabiliatadas(
                @RequestParam String numeroDocumento,
                @RequestParam String tipoDocumento,
                Principal principal) {
                try {
                        List<String> categorias = consultarCategoriasOrquestador.obtenerCategoriasHabilitadas(numeroDocumento, tipoDocumento);
                        return ResponseEntity.ok(categorias);
                } catch (EntityNotFoundException ex) {
                        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(List.of(ex.getMessage()));
                }
        }

        @PostMapping
        @PreAuthorize("hasAnyRole('ADMIN', 'INSPECTOR')")
        public ResponseEntity<?> emitirLicencia(@RequestBody LicenciaRequest datosLicencia, Principal principal) {
                datosLicencia.setAdminUser(principal.getName());
                try {
                Licencia licencia = emitirLicenciaOrquestador.emitirLicencia(datosLicencia);
                return ResponseEntity.status(HttpStatus.CREATED).body(licencia);
                } catch (NoCumpleParaLicenciaException ex) {
                return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(ex.getMessage());
                } catch (EntityNotFoundException ex){
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
                }
        }
    
}