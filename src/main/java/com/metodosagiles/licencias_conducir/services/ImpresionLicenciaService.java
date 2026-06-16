package com.metodosagiles.licencias_conducir.services;

import java.time.LocalDateTime;
import java.time.Period;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.metodosagiles.licencias_conducir.dto.ComprobantePagoDTO;
import com.metodosagiles.licencias_conducir.dto.DocumentosImpresionDTO;
import com.metodosagiles.licencias_conducir.dto.LicenciaPdfDTO;
import com.metodosagiles.licencias_conducir.model.AuditoriaImpresion;
import com.metodosagiles.licencias_conducir.model.Licencia;
import com.metodosagiles.licencias_conducir.model.Titular;
import com.metodosagiles.licencias_conducir.repository.AuditoriaImpresionRepository;
import com.metodosagiles.licencias_conducir.repository.LicenciaRepository;

@Service
public class ImpresionLicenciaService {

    private final LicenciaRepository licenciaRepository;
    private final AuditoriaImpresionRepository auditoriaRepository;
    private final PdfGeneratorService pdfGeneratorService;
    private final LicenciaServiceImpl licenciaService;

    public ImpresionLicenciaService(
            LicenciaRepository licenciaRepository,
            AuditoriaImpresionRepository auditoriaRepository,
            PdfGeneratorService pdfGeneratorService,
            LicenciaServiceImpl licenciaService) {

        this.licenciaRepository = licenciaRepository;
        this.auditoriaRepository = auditoriaRepository;
        this.pdfGeneratorService = pdfGeneratorService;
        this.licenciaService = licenciaService;
    }

    @Transactional
    public DocumentosImpresionDTO imprimirLicencia(
            Long licenciaId,
            String usuarioAdministrativo) {

        Licencia licencia = licenciaRepository.findById(licenciaId)
                .orElseThrow(() ->
                        new RuntimeException("Licencia no encontrada"));

        Titular titular = licencia.getTitular();
        int vigencia =
                calcularVigenciaEmitida(licencia);

        registrarAuditoria(
                licencia,
                usuarioAdministrativo);

        LicenciaPdfDTO licenciaDTO =
                construirLicenciaDTO(
                        licencia,
                        titular);

        ComprobantePagoDTO comprobanteDTO =
                construirComprobanteDTO(
                        titular,
                        licencia,
                        vigencia);

        byte[] licenciaPdf =
                pdfGeneratorService.generarLicencia(
                        licenciaDTO);

        byte[] comprobantePdf =
                pdfGeneratorService.generarComprobante(
                        comprobanteDTO);

        return new DocumentosImpresionDTO(
                licenciaPdf,
                comprobantePdf);
    }

    @Transactional
    public byte[] imprimirComprobante(
            Long licenciaId,
            String usuarioAdministrativo) {

        Licencia licencia = licenciaRepository.findById(licenciaId)
                .orElseThrow(() ->
                        new RuntimeException("Licencia no encontrada"));

        Titular titular = licencia.getTitular();
        int vigencia =
                calcularVigenciaEmitida(licencia);

        registrarAuditoria(
                licencia,
                usuarioAdministrativo);

        ComprobantePagoDTO comprobanteDTO =
                construirComprobanteDTO(
                        titular,
                        licencia,
                        vigencia);

        return pdfGeneratorService.generarComprobante(
                comprobanteDTO);
    }

    private void registrarAuditoria(
            Licencia licencia,
            String usuarioAdministrativo) {

        AuditoriaImpresion auditoria =
                new AuditoriaImpresion();

        auditoria.setLicencia(licencia);
        auditoria.setUsuarioAdministrativo(
                usuarioAdministrativo);

        auditoria.setFechaHora(
                LocalDateTime.now());

        auditoria.setAccion(
                "IMPRESION_LICENCIA");

        auditoriaRepository.save(auditoria);
    }

    private LicenciaPdfDTO construirLicenciaDTO(
            Licencia licencia,
            Titular titular) {

        LicenciaPdfDTO dto =
                new LicenciaPdfDTO();

        dto.setNombreCompleto(
                titular.getApellido()
                        + ", "
                        + titular.getNombre());

        dto.setDocumento(
                titular.getNumeroDocumento());

        dto.setDireccion(
                titular.getDireccion());

        dto.setGrupoSanguineo(
                titular.getGrupoSanguineo());

        dto.setFactorRh(
                titular.getFactorRh());

        dto.setDonante(
                titular.isDonanteOrganos());

        if (licencia.getObservaciones() != null
        && !licencia.getObservaciones().isEmpty()) {
                dto.setObservaciones(licencia.getObservaciones().getFirst());
        }

        dto.setClaseLicencia(
                formatearCategorias(
                        licencia.getCategoria()));

        dto.setFechaVencimiento(
                licencia.getFechaVencimiento());

        return dto;
    }

    private ComprobantePagoDTO construirComprobanteDTO(
            Titular titular,
            Licencia licencia,
            int vigencia) {

        ComprobantePagoDTO dto =
                new ComprobantePagoDTO();

        dto.setTitular(
                titular.getApellido()
                        + ", "
                        + titular.getNombre());

        dto.setDocumento(
                titular.getNumeroDocumento());

        dto.setCategorias(
                formatearCategorias(
                        licencia.getCategoria()));

        List<Float> costos =
                licenciaService.calcularCosto(
                        licencia,
                        vigencia);

        dto.setGastosAdministrativos(
                (double) (costos.get(costos.size() - 1)
                        - costos.get(costos.size() - 2)));

        dto.setCanon(
                costos.get(costos.size() - 2).doubleValue());

        return dto;
    }

    private int calcularVigenciaEmitida(Licencia licencia) {
        int edadAlEmitir =
                Period.between(
                        licencia.getTitular().getFechaNacimiento(),
                        licencia.getFechaEmision())
                        .getYears();
        int edadAlVencer =
                Period.between(
                        licencia.getTitular().getFechaNacimiento(),
                        licencia.getFechaVencimiento())
                        .getYears();

        return normalizarVigenciaPrecio(
                edadAlVencer - edadAlEmitir);
    }

    private int normalizarVigenciaPrecio(int vigencia) {
        if (vigencia <= 1) {
            return 1;
        }

        if (vigencia <= 3) {
            return 3;
        }

        if (vigencia <= 4) {
            return 4;
        }

        return 5;
    }

    private String formatearCategorias(List<String> categorias) {
        if (categorias == null || categorias.isEmpty()) {
            return "";
        }

        return categorias.stream()
                .filter(categoria -> categoria != null && !categoria.isBlank())
                .map(String::trim)
                .collect(Collectors.joining(", "));
    }
}
