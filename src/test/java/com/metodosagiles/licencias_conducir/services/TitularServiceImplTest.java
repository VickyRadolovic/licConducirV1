package com.metodosagiles.licencias_conducir.services;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.MockitoAnnotations;

import com.metodosagiles.licencias_conducir.exception.DuplicateDocumentException;
import com.metodosagiles.licencias_conducir.model.Titular;
import com.metodosagiles.licencias_conducir.repository.TitularRepository;

class TitularServiceImplTest {

    @Mock
    private TitularRepository titularRepository;

    @InjectMocks
    private TitularServiceImpl titularService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void isUnderage_shouldReturnTrueForUnder17() {
        Titular titular = new Titular();
        titular.setFechaNacimiento(LocalDate.now().minusYears(16));

        assertTrue(titularService.isUnderage(titular));
    }

    @Test
    void isUnderage_shouldReturnFalseForExactly17YearsOld() {
        Titular titular = new Titular();
        titular.setFechaNacimiento(LocalDate.now().minusYears(17));

        assertFalse(titularService.isUnderage(titular));
    }

    @Test
    void isUnderage_shouldReturnFalseForOlderThan17() {
        Titular titular = new Titular();
        titular.setFechaNacimiento(LocalDate.now().minusYears(20));

        assertFalse(titularService.isUnderage(titular));
    }

    @Test
    void isUnderage_shouldThrowExceptionIfFechaNacimientoIsNull() {
        Titular titular = new Titular();
        titular.setFechaNacimiento(null);

        Exception exception = assertThrows(
                IllegalArgumentException.class,
                () -> titularService.isUnderage(titular)
        );

        assertEquals(
                "Fecha de nacimiento cannot be null.",
                exception.getMessage()
        );
    }

    @Test
    void existsByTipoDocumentoAndNumeroDocumento_shouldReturnTrueIfExists() {
        when(titularRepository.findByTipoDocumentoAndNumeroDocumento(
                "DNI",
                "12345678"
        )).thenReturn(Optional.of(new Titular()));

        assertTrue(
                titularService.existsByTipoDocumentoAndNumeroDocumento(
                        "DNI",
                        "12345678"
                )
        );
    }

    @Test
    void existsByTipoDocumentoAndNumeroDocumento_shouldReturnFalseIfNotExists() {
        when(titularRepository.findByTipoDocumentoAndNumeroDocumento(
                "DNI",
                "12345678"
        )).thenReturn(Optional.empty());

        assertFalse(
                titularService.existsByTipoDocumentoAndNumeroDocumento(
                        "DNI",
                        "12345678"
                )
        );
    }

    @Test
    void saveTitular_shouldSaveWhenValid() {
        Titular titular = new Titular();
        titular.setFechaNacimiento(LocalDate.now().minusYears(20));
        titular.setTipoDocumento("DNI");
        titular.setNumeroDocumento("12345678");

        when(titularRepository.findByTipoDocumentoAndNumeroDocumento(
                anyString(),
                anyString()
        )).thenReturn(Optional.empty());

        when(titularRepository.save(any(Titular.class)))
                .thenReturn(titular);

        Titular savedTitular = titularService.saveTitular(titular);

        assertNotNull(savedTitular);
        verify(titularRepository, times(1)).save(titular);
    }

    @Test
    void saveTitular_shouldThrowExceptionWhenUnderage() {
        Titular titular = new Titular();
        titular.setFechaNacimiento(LocalDate.now().minusYears(10));

        Exception exception = assertThrows(
                IllegalArgumentException.class,
                () -> titularService.saveTitular(titular)
        );

        assertEquals(
                "Titular must be at least 17 years old.",
                exception.getMessage()
        );

        verify(titularRepository, never())
                .save(any(Titular.class));
    }

    @Test
    void saveTitular_shouldThrowExceptionWhenDocumentAlreadyExists() {
        Titular titular = new Titular();
        titular.setFechaNacimiento(LocalDate.now().minusYears(20));
        titular.setTipoDocumento("DNI");
        titular.setNumeroDocumento("12345678");

        when(titularRepository.findByTipoDocumentoAndNumeroDocumento(
                "DNI",
                "12345678"
        )).thenReturn(Optional.of(new Titular()));

        DuplicateDocumentException exception = assertThrows(
                DuplicateDocumentException.class,
                () -> titularService.saveTitular(titular)
        );

        assertEquals(
                "Documento duplicado: el titular ya existe con el tipo y número de documento proporcionados.",
                exception.getMessage()
        );

        verify(titularRepository, never())
                .save(any(Titular.class));
    }
}

