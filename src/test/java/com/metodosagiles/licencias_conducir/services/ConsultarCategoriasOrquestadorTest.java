package com.metodosagiles.licencias_conducir.services;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.MockitoAnnotations;

import com.metodosagiles.licencias_conducir.model.Licencia;
import com.metodosagiles.licencias_conducir.model.Titular;



public class ConsultarCategoriasOrquestadorTest {    
    @Mock
    private LicenciaServiceImpl licenciaService;

    @Mock
    private TitularServiceImpl titularService;

    @InjectMocks
    private ConsultarCategoriasOrquestador orquestador;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // =========================================================================
    // ESCENARIO 1: Camino Feliz - Titular encontrado con éxito
    // =========================================================================
    @Test
    public void testObtenerCategoriasHabilitadas_TitularExiste_RetornaCategorias() {
        // 1. ARRANGE
        String dni = "12345678";
        String tipoDocStr = "DNI"; // Asumo que tenés un enum TipoDocumento con el valor DNI
        
        Titular titularDummy = new Titular();
        titularDummy.setId(1L);
        titularDummy.setFechaNacimiento(LocalDate.now().minusYears(25));

        List<String> categoriasEsperadas = Arrays.asList("A", "B");

        // Mock 1: Cuando el orquestador busque al titular, devolvemos nuestro dummy
        when(titularService.findByTipoDocumentoAndNumeroDocumento(tipoDocStr, dni))
                .thenReturn(titularDummy);

        // Mock 2: Cuando se le pase la licencia al servicio de licencias, devolvemos la lista esperada
        // Usamos 'any(Licencia.class)' porque la licencia se instancia adentro del método
        when(licenciaService.obtenerCategoriasHabilitadas(any(Licencia.class)))
                .thenReturn(categoriasEsperadas);

        // 2. ACT
        List<String> resultado = orquestador.obtenerCategoriasHabilitadas(dni, tipoDocStr);

        // 3. ASSERT
        assertNotNull(resultado);
        assertEquals(2, resultado.size(), "Debería devolver 2 categorías");
        assertTrue(resultado.containsAll(categoriasEsperadas));

        // Verificaciones de comportamiento: Certificar que se llamó a ambos servicios una sola vez
        verify(titularService, times(1)).findByTipoDocumentoAndNumeroDocumento(tipoDocStr, dni);
        
        // Verificación avanzada opcional: Comprobamos que la licencia que se le pasó al servicio de licencias
        // realmente contiene al titular que encontramos en el paso 1.
        verify(licenciaService, times(1)).obtenerCategoriasHabilitadas(
            argThat(licenciaAux -> licenciaAux.getTitular() != null && licenciaAux.getTitular().getId().equals(1L))
        );
    }

    // =========================================================================
    // ESCENARIO 2: El titular no existe (Lanza excepción del servicio)
    // =========================================================================
    @Test
    public void testObtenerCategoriasHabilitadas_TitularNoExiste_LanzaExcepcion() {
        // 1. ARRANGE
        String dni = "99999999";
        String tipoDocStr = "DNI";

        // Mock: Forzamos a que el servicio de titulares lance un RuntimeException (o tu excepción personalizada, ej: EntityNotFoundException)
        when(titularService.findByTipoDocumentoAndNumeroDocumento(tipoDocStr, dni))
                .thenThrow(new RuntimeException("Titular no encontrado"));

        // 2. ACT & ASSERT
        assertThrows(RuntimeException.class, () -> {
            orquestador.obtenerCategoriasHabilitadas(dni, tipoDocStr);
        }, "Se esperaba que el orquestador propague la excepción si el titular no existe");

        // Verificamos que se intentó buscar al titular
        verify(titularService, times(1)).findByTipoDocumentoAndNumeroDocumento(tipoDocStr, dni);
        
        // ¡MUY IMPORTANTE!: Si el titular no existe, el código nunca debió llamar al servicio de licencias
        verifyNoInteractions(licenciaService);
    }
}
