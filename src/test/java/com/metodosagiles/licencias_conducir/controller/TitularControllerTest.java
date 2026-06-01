package com.metodosagiles.licencias_conducir.controller;

import java.time.LocalDate;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import com.metodosagiles.licencias_conducir.dto.ApiErrorResponse;
import com.metodosagiles.licencias_conducir.dto.TitularRequest;
import com.metodosagiles.licencias_conducir.dto.TitularResponse;
import com.metodosagiles.licencias_conducir.exception.DuplicateDocumentException;
import com.metodosagiles.licencias_conducir.model.Titular;
import com.metodosagiles.licencias_conducir.services.TitularAltaOrquestador;

class TitularControllerTest {

    @Mock
    private TitularAltaOrquestador titularAltaOrquestador;

    @InjectMocks
    private TitularController titularController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void crearTitular_shouldReturnCreatedWhenSaveSucceeds() {
        TitularRequest request = new TitularRequest();
        request.setTipoDocumento("DNI");
        request.setNumeroDocumento("12345678");
        request.setApellido("Perez");
        request.setNombre("Juan");
        request.setFechaNacimiento(LocalDate.now().minusYears(20));
        request.setDireccion("Calle Falsa 123");
        request.setGrupoSanguineo("O+");
        request.setFactorRh("Positivo");
        request.setDonanteOrganos(true);
        request.setClasesSolicitadas(Collections.singleton("B"));

        Titular saved = new Titular();
        saved.setId(1L);
        saved.setTipoDocumento("DNI");
        saved.setNumeroDocumento("12345678");
        saved.setApellido("Perez");
        saved.setNombre("Juan");
        saved.setFechaNacimiento(request.getFechaNacimiento());
        saved.setDireccion(request.getDireccion());
        saved.setGrupoSanguineo(request.getGrupoSanguineo());
        saved.setFactorRh(request.getFactorRh());
        saved.setDonanteOrganos(request.isDonanteOrganos());
        saved.setClasesSolicitadas(request.getClasesSolicitadas());
        saved.setAdminUser("admin-user");
        saved.setTransactionDate(java.time.LocalDateTime.now());

        when(titularAltaOrquestador.crearTitular(any(Titular.class), eq("admin-user")))
                .thenReturn(saved);

        ResponseEntity<?> response = titularController.crearTitular("admin-user", request);

        assertEquals(201, response.getStatusCode().value());
        Object respBody = response.getBody();
        assertNotNull(respBody);
        assertEquals(TitularResponse.class, respBody.getClass());
        TitularResponse body = (TitularResponse) respBody;
        assertEquals(1L, body.getId());
        assertEquals("admin-user", body.getAdminUser());
    }

    @Test
    void crearTitular_shouldReturnConflictWhenDuplicateDocument() {
        TitularRequest request = new TitularRequest();
        request.setTipoDocumento("DNI");
        request.setNumeroDocumento("12345678");
        request.setFechaNacimiento(LocalDate.now().minusYears(20));

        when(titularAltaOrquestador.crearTitular(any(Titular.class), eq("admin-user")))
                .thenThrow(new DuplicateDocumentException("Documento duplicado: el titular ya existe."));

        ResponseEntity<?> response = titularController.crearTitular("admin-user", request);

        assertEquals(409, response.getStatusCode().value());
        Object respBody = response.getBody();
        assertNotNull(respBody);
        assertEquals(ApiErrorResponse.class, respBody.getClass());
        ApiErrorResponse error = (ApiErrorResponse) respBody;
        assertEquals("DOCUMENT_DUPLICATE", error.getErrorCode());
        assertEquals("Documento duplicado: el titular ya existe.", error.getMessage());
    }
}
