package com.metodosagiles.licencias_conducir.services;

import java.time.LocalDate;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.metodosagiles.licencias_conducir.dto.LicenciaRequest;
import com.metodosagiles.licencias_conducir.model.Licencia;
import com.metodosagiles.licencias_conducir.model.Titular;

@ExtendWith(MockitoExtension.class)
public class EmitirLicenciaOrquestadorTest {
    @Mock
    private LicenciaServiceImpl licenciaService;

    @Mock
    private TitularServiceImpl titularService;

    @InjectMocks
    private EmitirLicenciaOrquestador orquestador;

    // =========================================================================
    // ESCENARIO 1: Emisión Exitosa (Camino Feliz)
    // =========================================================================
    @Test
    public void testEmitirLicencia_Exitoso_RetornaLicenciaConfigurada() {
        // 1. ARRANGE (Preparar Datos de Entrada)
        LicenciaRequest request = new LicenciaRequest();
        request.setTipoDocumento("DNI"); // Ajusta según uses String o Enum en tu Request
        request.setNumeroDocumento("12345678");
        request.setCategoria(Arrays.asList("B"));
        request.setAdminUser("admin_user");
        request.setObservaciones(Arrays.asList("Ninguna"));

        // Creamos un titular que cumple hoy 30 años
        Titular titularDummy = new Titular();
        titularDummy.setId(5L);
        titularDummy.setFechaNacimiento(LocalDate.now().minusYears(30));

        // CONFIGURACIÓN DE MOCKS
        when(titularService.findByTipoDocumentoAndNumeroDocumento(request.getTipoDocumento(), request.getNumeroDocumento()))
                .thenReturn(titularDummy);
        
        when(licenciaService.esPrimeraLicencia(titularDummy)).thenReturn(true);
        
        // Simulamos que la vigencia calculada es de 5 años
        when(licenciaService.calcularVigencia(any(Licencia.class), anyBoolean())).thenReturn(5L);

        // 2. ACT (Ejecutar el método)
        Licencia resultado = orquestador.emitirLicencia(request);

        // 3. ASSERT (Verificaciones de Datos Básicos)
        assertNotNull(resultado);
        assertEquals(titularDummy, resultado.getTitular());
        assertEquals("Activa", resultado.getEstado());
        assertEquals("admin_user", resultado.getAdminUser());
        assertEquals(Arrays.asList("Ninguna"), resultado.getObservaciones());
        assertEquals(LocalDate.now(), resultado.getFechaEmision());

        // VERIFICACIÓN DE LA REGLA DEL CUMPLEAÑOS
        // Si nació hace 30 años y la vigencia es 5, el vencimiento debe ser exactamente en su cumpleaños número 35
        LocalDate vencimientoEsperado = titularDummy.getFechaNacimiento().plusYears(30 + 5);
        assertEquals(vencimientoEsperado, resultado.getFechaVencimiento(), 
                "La fecha de vencimiento debe coincidir con el cumpleaños número 35 del titular");

        // VERIFICACIONES DE COMPORTAMIENTO (Interacciones con Servicios)
        verify(titularService, times(1)).findByTipoDocumentoAndNumeroDocumento(request.getTipoDocumento(), request.getNumeroDocumento());
        verify(licenciaService, times(1)).esPrimeraLicencia(titularDummy);
        verify(licenciaService, times(1)).calcularVigencia(any(Licencia.class), eq(true));
        verify(licenciaService, times(1)).validarLicencia(resultado);
        verify(licenciaService, times(1)).guardarLicencia(resultado);
    }

    // =========================================================================
    // ESCENARIO 2: Falla la Validación de la Licencia
    // =========================================================================
    @Test
    public void testEmitirLicencia_FallaValidacion_NoGuardaLicencia() {
        // 1. ARRANGE
        LicenciaRequest request = new LicenciaRequest();
        request.setTipoDocumento("DNI");
        request.setNumeroDocumento("87654321");
        request.setCategoria(Arrays.asList("C"));

        Titular titularDummy = new Titular();
        titularDummy.setFechaNacimiento(LocalDate.now().minusYears(20)); // 20 años (Invalido para Clase C, requiere 21)

        when(titularService.findByTipoDocumentoAndNumeroDocumento(request.getTipoDocumento(), request.getNumeroDocumento()))
                .thenReturn(titularDummy);
        when(licenciaService.esPrimeraLicencia(titularDummy)).thenReturn(false);
        when(licenciaService.calcularVigencia(any(Licencia.class), anyBoolean())).thenReturn(3L);

        // Forzamos a que el método void validarLicencia lance la excepción de negocio
        doThrow(new RuntimeException("Edad minima para licencia 'C' es 21 años"))
                .when(licenciaService).validarLicencia(any(Licencia.class));

        // 2. ACT & ASSERT
        assertThrows(RuntimeException.class, () -> {
            orquestador.emitirLicencia(request);
        }, "Se esperaba que falle la emisión debido a las reglas de validación");

        // Aseguramos que se intentó validar pero NUNCA se llegó a guardar en la base de datos
        verify(licenciaService, times(1)).validarLicencia(any(Licencia.class));
        verify(licenciaService, times(0)).guardarLicencia(any(Licencia.class));
    }
}
