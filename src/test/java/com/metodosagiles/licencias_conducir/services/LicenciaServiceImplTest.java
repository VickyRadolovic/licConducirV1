/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */
package com.metodosagiles.licencias_conducir.services;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.MockitoAnnotations;

import com.metodosagiles.licencias_conducir.exception.NoCumpleParaLicenciaException;
import com.metodosagiles.licencias_conducir.model.Licencia;
import com.metodosagiles.licencias_conducir.model.LicenciaPrecio;
import com.metodosagiles.licencias_conducir.model.Titular;
import com.metodosagiles.licencias_conducir.repository.LicenciaPrecioRepository;
import com.metodosagiles.licencias_conducir.repository.LicenciaRepository;


public class LicenciaServiceImplTest {
    
    public LicenciaServiceImplTest() {
    }
    
    @Mock
    private LicenciaRepository repoLicencia;

    @Mock
    private LicenciaPrecioRepository repoLicenciaPrecio;

    @InjectMocks
    private LicenciaServiceImpl licenciaService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * Test of validarLicencia method, of class LicenciaServiceImpl.
     */
    @Test
    public void testValidarLicencia_EdadValida_CatA() {
        Licencia lic = new Licencia();
        Titular titular = new Titular();
        titular.setFechaNacimiento(LocalDate.now().minusYears(34)); // Edad 34 años
        lic.setTitular(titular);
        lic.setCategoria(Arrays.asList("A"));

        boolean resultado = licenciaService.validarLicencia(lic);
        
        assertTrue(resultado);
    }

    @Test
    public void testValidarLicencia_EdadValida_CatB() {
        Licencia lic = new Licencia();
        Titular titular = new Titular();
        titular.setFechaNacimiento(LocalDate.now().minusYears(34)); // Edad 34 años
        lic.setTitular(titular);
        lic.setCategoria(Arrays.asList("B"));

        boolean resultado = licenciaService.validarLicencia(lic);
        
        assertTrue(resultado);
    }

    @Test
    public void testValidarLicencia_EdadValida_CatC_LicenciaBCorrecta() {
    
        Titular titular = new Titular();
        titular.setId(10L);

        titular.setFechaNacimiento(LocalDate.now().minusYears(34)); 

        Licencia lic = new Licencia();
        lic.setTitular(titular);
        lic.setCategoria(Arrays.asList("C"));

        when(repoLicencia.tieneExperienciaConLicenciaB(eq(10L), any(LocalDate.class)))
                .thenReturn(true);

        boolean resultado = licenciaService.validarLicencia(lic);

        assertTrue(resultado);
    }

    @Test
    public void testValidarLicencia_EdadValida_CatD_LicenciaBCorrecta() {
    
        Titular titular = new Titular();
        titular.setId(10L);

        titular.setFechaNacimiento(LocalDate.now().minusYears(34)); 

        Licencia lic = new Licencia();
        lic.setTitular(titular);
        lic.setCategoria(Arrays.asList("D"));

        when(repoLicencia.tieneExperienciaConLicenciaB(eq(10L), any(LocalDate.class)))
                .thenReturn(true);

        boolean resultado = licenciaService.validarLicencia(lic);

        assertTrue(resultado);
    }

    @Test
    public void testValidarLicencia_EdadValida_CatE_LicenciaBCorrecta() {
    
        Titular titular = new Titular();
        titular.setId(10L);

        titular.setFechaNacimiento(LocalDate.now().minusYears(34)); 

        Licencia lic = new Licencia();
        lic.setTitular(titular);
        lic.setCategoria(Arrays.asList("E"));

        when(repoLicencia.tieneExperienciaConLicenciaB(eq(10L), any(LocalDate.class)))
                .thenReturn(true);

        boolean resultado = licenciaService.validarLicencia(lic);

        assertTrue(resultado);
    }


    //Tests Edad Invalida
    @Test
    public void testValidarLicencia_EdadInvalida_CatA() {
        // Arrange: Creamos un titular de 15 años
        Titular titular = new Titular();
        titular.setFechaNacimiento(LocalDate.now().minusYears(15)); 
        
        Licencia lic = new Licencia();
        lic.setTitular(titular);
        lic.setCategoria(Arrays.asList("A"));

        // Act & Assert
        assertThrows(NoCumpleParaLicenciaException.class, () -> {
            licenciaService.validarLicencia(lic);
        });
    }

    @Test
    public void testValidarLicencia_EdadInvalida_CatC() {
        // Arrange: Creamos un titular de 20 años
        Titular titular = new Titular();
        titular.setFechaNacimiento(LocalDate.now().minusYears(20)); 
        
        Licencia lic = new Licencia();
        lic.setTitular(titular);
        lic.setCategoria(Arrays.asList("C"));

        // Act & Assert
        assertThrows(NoCumpleParaLicenciaException.class, () -> {
            licenciaService.validarLicencia(lic);
        });
    }

    //Tests experiencia incorrecta
    @Test
    public void testValidarLicencia_EdadValida_CatC_LicenciaBIncorrecta() {
        // 1. ARRANGE (Preparar los datos)
        Titular titular = new Titular();
        titular.setId(15L);
        // Edad válida (30 años) para que supere el primer filtro de edad
        titular.setFechaNacimiento(LocalDate.now().minusYears(30)); 

        Licencia lic = new Licencia();
        lic.setTitular(titular);
        lic.setCategoria(Arrays.asList("C"));

        // CONFIGURACIÓN DEL MOCK: 
        // Forzamos al repositorio a devolver 'false' (No tiene el año de experiencia requerido)
        when(repoLicencia.tieneExperienciaConLicenciaB(eq(15L), any(LocalDate.class)))
                .thenReturn(false);

        // 2. ACT & ASSERT (Ejecutar y verificar que se lance la excepción)
        NoCumpleParaLicenciaException excepcionLanzada = assertThrows(
            NoCumpleParaLicenciaException.class, 
            () -> {
                licenciaService.validarLicencia(lic);
            },
            "Se esperaba que el método fallara si el titular no tiene experiencia en Clase B"
        );

        // OPCIONAL: Puedes verificar que el mensaje de la excepción sea el correcto
        String mensajeEsperado = "El titular necesita un año de experiencia en clase 'B'";
        assertTrue(excepcionLanzada.getMessage().contains(mensajeEsperado));
    }


    //Categoria no valida
    @Test
    public void testValidarLicencia_CatIncorrecta() {
        Licencia lic = new Licencia();
        Titular titular = new Titular();
        titular.setFechaNacimiento(LocalDate.now().minusYears(34)); // Edad 34 años
        lic.setTitular(titular);
        lic.setCategoria(Arrays.asList("J"));

        boolean resultado = licenciaService.validarLicencia(lic);
        
        assertFalse(resultado);
    }

    @Test
    public void testValidarLicencia_Exitoso_CategoriasAyBJuntas() {
        // 1. ARRANGE (Titular con 25 años -> Válido para ambas)
        Titular titular = new Titular();
        titular.setFechaNacimiento(LocalDate.now().minusYears(25)); 
        
        Licencia lic = new Licencia();
        lic.setTitular(titular);
        // Agregamos ambas categorías a la lista
        lic.setCategoria(Arrays.asList("A", "B"));

        // 2. ACT
        boolean resultado = licenciaService.validarLicencia(lic);

        // 3. ASSERT
        assertTrue(resultado, "Debería permitir emitir ambas licencias a un mayor de 17 años");
    }

    @Test
    public void testValidarLicencia_EdadInvalida_CategoriasAyB() {
        // 1. ARRANGE (Titular con 15 años -> Inválido)
        Titular titular = new Titular();
        titular.setFechaNacimiento(LocalDate.now().minusYears(15)); 
        
        Licencia lic = new Licencia();
        lic.setTitular(titular);
        lic.setCategoria(Arrays.asList("A", "B"));

        // 2. ACT & ASSERT (Esperamos la excepción de negocio)
        NoCumpleParaLicenciaException excepcionLanzada = assertThrows(
            NoCumpleParaLicenciaException.class, 
            () -> {
                licenciaService.validarLicencia(lic);
            },
            "Se esperaba una excepción porque el titular tiene 15 años"
        );

        // Verificamos que el mensaje contenga el texto correspondiente a la restricción
        assertTrue(excepcionLanzada.getMessage().contains("Edad minima para licencia 'A' es 17 años"));
    }

    @Test
    public void testValidarLicencia_CategoriasAyC_Incompatibles() {
        // 1. ARRANGE (Titular con 23 años -> Inválido)
        Titular titular = new Titular();
        titular.setFechaNacimiento(LocalDate.now().minusYears(23)); 
        
        Licencia lic = new Licencia();
        lic.setTitular(titular);
        lic.setCategoria(Arrays.asList("A", "C"));

        // 2. ACT & ASSERT (Esperamos la excepción de negocio)
        NoCumpleParaLicenciaException excepcionLanzada = assertThrows(
            NoCumpleParaLicenciaException.class, 
            () -> {
                licenciaService.validarLicencia(lic);
            },
            "Una licencia no puede tener categorías de clase 'A' o 'B' junto con categorías de clase 'C', 'D' o 'E'"
        );
        // Verificamos que el mensaje contenga el texto correspondiente a la restricción
        assertTrue(excepcionLanzada.getMessage().contains("Una licencia no puede tener categorías de clase 'A' o 'B' junto con categorías de clase 'C', 'D' o 'E'"));
    }

    @Test
    public void testValidarLicencia_SinCategoria() {
        // 1. ARRANGE (Titular con 23 años -> Inválido)
        Titular titular = new Titular();
        titular.setFechaNacimiento(LocalDate.now().minusYears(23)); 
        
        Licencia lic = new Licencia();
        lic.setTitular(titular);
        lic.setCategoria(Arrays.asList());

        // 2. ACT & ASSERT (Esperamos la excepción de negocio)
        NoCumpleParaLicenciaException excepcionLanzada = assertThrows(
            NoCumpleParaLicenciaException.class, 
            () -> {
                licenciaService.validarLicencia(lic);
            },
            "La licencia debe tener al menos una categoría"
        );
        // Verificamos que el mensaje contenga el texto correspondiente a la restricción
        assertTrue(excepcionLanzada.getMessage().contains("La licencia debe tener al menos una categoría"));
    }




    /**
     * Test of calcularVigencia method, of class LicenciaServiceImpl.
     */
    @Test
    public void testCalcularVigencia_Menor21_EsPrimeraVez() {
        // Arrange: Persona de 19 años, es primera vez
        Titular titular = new Titular();
        titular.setFechaNacimiento(LocalDate.now().minusYears(19));
        
        Licencia licencia = new Licencia();
        licencia.setTitular(titular);
        
        // Act
        long vigencia = licenciaService.calcularVigencia(licencia, true);
        
        // Assert
        assertEquals(1, vigencia);
    }

    @Test
    public void testCalcularVigencia_Menor21_NoEsPrimeraVez() {
        // Arrange: Persona de 20 años, ya tuvo licencia antes
        Titular titular = new Titular();
        titular.setFechaNacimiento(LocalDate.now().minusYears(20));
        
        Licencia licencia = new Licencia();
        licencia.setTitular(titular);
        
        // Act
        long vigencia = licenciaService.calcularVigencia(licencia, false);
        
        // Assert
        assertEquals(3, vigencia);
    }

    @Test
    public void testCalcularVigencia_Entre21y47_EsPrimeraVez() {
        // Arrange: Persona de 31 años, ya tuvo licencia antes
        Titular titular = new Titular();
        titular.setFechaNacimiento(LocalDate.now().minusYears(31));
        
        Licencia licencia = new Licencia();
        licencia.setTitular(titular);
        
        // Act
        long vigencia = licenciaService.calcularVigencia(licencia, true);
        
        // Assert
        assertEquals(5, vigencia);
    }

    @Test
    public void testCalcularVigencia_Entre21y47_NoEsPrimeraVez() {
        // Arrange: Persona de 31 años, ya tuvo licencia antes
        Titular titular = new Titular();
        titular.setFechaNacimiento(LocalDate.now().minusYears(31));
        
        Licencia licencia = new Licencia();
        licencia.setTitular(titular);
        
        // Act
        long vigencia = licenciaService.calcularVigencia(licencia, false);
        
        // Assert
        assertEquals(5, vigencia);
    }

    @Test
    public void testCalcularVigencia_Entre47y61_EsPrimeraVez() {
        // Arrange: Persona de 53 años, ya tuvo licencia antes
        Titular titular = new Titular();
        titular.setFechaNacimiento(LocalDate.now().minusYears(53));
        
        Licencia licencia = new Licencia();
        licencia.setTitular(titular);
        
        // Act
        long vigencia = licenciaService.calcularVigencia(licencia, true);
        
        // Assert
        assertEquals(4, vigencia);
    }

    @Test
    public void testCalcularVigencia_Entre47y61_NoEsPrimeraVez() {
        // Arrange: Persona de 53 años, ya tuvo licencia antes
        Titular titular = new Titular();
        titular.setFechaNacimiento(LocalDate.now().minusYears(53));
        
        Licencia licencia = new Licencia();
        licencia.setTitular(titular);
        
        // Act
        long vigencia = licenciaService.calcularVigencia(licencia, false);
        
        // Assert
        assertEquals(4, vigencia);
    }

    @Test
    public void testCalcularVigencia_Entre61t71_EsPrimeraVez() {
        // Arrange: Persona de 65 años, ya tuvo licencia antes
        Titular titular = new Titular();
        titular.setFechaNacimiento(LocalDate.now().minusYears(65));
        
        Licencia licencia = new Licencia();
        licencia.setTitular(titular);
        
        // Act
        long vigencia = licenciaService.calcularVigencia(licencia, true);
        
        // Assert
        assertEquals(3, vigencia);
    }

    @Test
    public void testCalcularVigencia_Entre61y71_NoEsPrimeraVez() {
        // Arrange: Persona de 65 años, ya tuvo licencia antes
        Titular titular = new Titular();
        titular.setFechaNacimiento(LocalDate.now().minusYears(65));
        
        Licencia licencia = new Licencia();
        licencia.setTitular(titular);
        
        // Act
        long vigencia = licenciaService.calcularVigencia(licencia, false);
        
        // Assert
        assertEquals(3, vigencia);
    }

    @Test
    public void testCalcularVigencia_Mayor71_EsPrimeraVez() {
        // Arrange: Persona de 80 años, ya tuvo licencia antes
        Titular titular = new Titular();
        titular.setFechaNacimiento(LocalDate.now().minusYears(80));
        
        Licencia licencia = new Licencia();
        licencia.setTitular(titular);
        
        // Act
        long vigencia = licenciaService.calcularVigencia(licencia, true);
        
        // Assert
        assertEquals(1, vigencia);
    }

    @Test
    public void testCalcularVigencia_Mayor71_NoEsPrimeraVez() {
        // Arrange: Persona de 80 años, ya tuvo licencia antes
        Titular titular = new Titular();
        titular.setFechaNacimiento(LocalDate.now().minusYears(80));
        
        Licencia licencia = new Licencia();
        licencia.setTitular(titular);
        
        // Act
        long vigencia = licenciaService.calcularVigencia(licencia, false);
        
        // Assert
        assertEquals(1, vigencia);
    }

    /**
     * Test of guardarLicencia method, of class LicenciaServiceImpl.
     */
    @Test
    public void testGuardarLicencia() {
        // 1. ARRANGE (Preparar el escenario)
        Licencia licenciaDummy = new Licencia();
        
        // Configuramos el comportamiento del mock (cuando se salve la licencia, que devuelva la misma licencia)
        when(repoLicencia.save(licenciaDummy)).thenReturn(licenciaDummy);

        // 2. ACT (Ejecutar la acción)
        licenciaService.guardarLicencia(licenciaDummy);

        // 3. ASSERT / VERIFY (Verificar el comportamiento)
        // Comprobamos que el método .save() del repositorio se ejecutó exactamente 1 vez y con nuestro objeto
        verify(repoLicencia, times(1)).save(licenciaDummy);
    }
    

    /**
     * Test of esPrimeraLicencia method, of class LicenciaServiceImpl.
     */
    @Test
    public void testEsPrimeraLicencia_FechaFutura() {
        // Arrange: Titular con fecha de nacimiento en el futuro (mañana)
        Titular titular = new Titular();
        titular.setFechaNacimiento(LocalDate.now().plusDays(1));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            licenciaService.esPrimeraLicencia(titular);
        }, "Debería lanzar excepción si la fecha de nacimiento es posterior a hoy");
    }


    @Test
    public void testEsPrimeraLicencia_SinLicenciasPrevias() {
        // Arrange: Titular válido de 25 años
        Titular titular = new Titular();
        titular.setId(1L);
        titular.setFechaNacimiento(LocalDate.now().minusYears(25));

        // Mock: Cuando busque licencias de este titular, devolvemos una lista VACÍA
        when(repoLicencia.findByTitularId(1L)).thenReturn(Collections.emptyList());

        // Act
        boolean resultado = licenciaService.esPrimeraLicencia(titular);

        // Assert
        assertTrue(resultado, "Debería ser true porque el repositorio no encontró licencias previas");
        verify(repoLicencia, times(1)).findByTitularId(1L);
    }

    
    @Test
    public void testEsPrimeraLicencia_ConLicenciasPrevias() {
        // Arrange: Titular válido de 30 años
        Titular titular = new Titular();
        titular.setId(2L);
        titular.setFechaNacimiento(LocalDate.now().minusYears(30));

        // Creamos una lista simulada que ya contiene una licencia vieja
        List<Licencia> licenciasExistentes = new ArrayList<>();
        licenciasExistentes.add(new Licencia());

        // Mock: Al buscar, el repositorio encuentra que ya tiene historial
        when(repoLicencia.findByTitularId(2L)).thenReturn(licenciasExistentes);

        // Act
        boolean resultado = licenciaService.esPrimeraLicencia(titular);

        // Assert
        assertFalse(resultado, "Debería ser false porque el titular ya tiene al menos una licencia registrada");
        verify(repoLicencia, times(1)).findByTitularId(2L);
    }


    /**
     * Test of calcularCosto method, of class LicenciaServiceImpl.
     */
    @Test
    public void testCalcularCosto_MultiplesCategorias() {
        // Arrange: Licencia con dos categorías ("A" y "B") y vigencia de 3 años
        Licencia lic = new Licencia();
        lic.setCategoria(Arrays.asList("A", "B"));
        int vigencia = 3;

        // Simulamos los objetos que devolvería la base de datos según tu tabla de precios:
        // Clase A por 3 años = $25.0 | Clase B por 3 años = $25.0
        LicenciaPrecio precioA = new LicenciaPrecio("A", 3, 25.0);
        LicenciaPrecio precioB = new LicenciaPrecio("B", 3, 25.0);

        when(repoLicenciaPrecio.findByClaseAndVigenciaAnios("A", 3)).thenReturn(Optional.of(precioA));
        when(repoLicenciaPrecio.findByClaseAndVigenciaAnios("B", 3)).thenReturn(Optional.of(precioB));

        // Act: Ejecutamos el método
        List<Float> resultado = licenciaService.calcularCosto(lic, vigencia);

        // Assert: Verificaciones
        // La lista debería tener 4 elementos: [25.0, 25.0, 50.0, 58.0]
        assertEquals(4, resultado.size(), "La lista resultante debería tener 4 elementos");
        
        // Precios individuales
        assertEquals(25.0f, resultado.get(0), "El primer elemento debe ser el precio de la Cat A");
        assertEquals(25.0f, resultado.get(1), "El segundo elemento debe ser el precio de la Cat B");
        
        // Suma de los precios (25.0 + 25.0 = 50.0)
        assertEquals(50.0f, resultado.get(2), "El tercer elemento debe ser la suma de los precios base");
        
        // Suma total + $8.0 de gastos administrativos (50.0 + 8.0 = 58.0)
        assertEquals(58.0f, resultado.get(3), "El último elemento debe ser el total más los $8.0");
    }

    @Test
    public void testCalcularCosto_CategoriaInexistente() {
        // Arrange: Una licencia con una categoría "Z" que no existe en nuestro catálogo
        Licencia lic = new Licencia();
        lic.setCategoria(Arrays.asList("Z"));
        int vigencia = 5;

        // Forzamos al repositorio a devolver un Optional vacío
        when(repoLicenciaPrecio.findByClaseAndVigenciaAnios("Z", 5)).thenReturn(Optional.empty());

        // Act & Assert: Comprobamos que lance la excepción por la categoría inválida
        RuntimeException excepcionLanzada = assertThrows(
            RuntimeException.class, 
            () -> {
                licenciaService.calcularCosto(lic, vigencia);
            },
            "Se esperaba una excepción porque la categoría Z no tiene precio asignado"
        );

        // Opcional: Validar que el mensaje de error sea el correcto
        assertTrue(excepcionLanzada.getMessage().contains("Precio no encontrado para la categoría: Z"));
    }


    /**
     * Test of obtenerCategoriasHabilitadas method, of class LicenciaServiceImpl.
     */
    @Test
    public void testObtenerCategoriasHabilitadas_MenorDe17_RetornaListaVacia() {
        // Arrange: Persona de 16 años
        Titular titular = new Titular();
        titular.setId(99L);
        titular.setFechaNacimiento(LocalDate.now().minusYears(16));
        
        Licencia licencia = new Licencia();
        licencia.setTitular(titular);

        // Act
        List<String> resultado = licenciaService.obtenerCategoriasHabilitadas(licencia);

        // Assert
        assertTrue(resultado.isEmpty(), "Un menor de 17 años no debería tener categorías habilitadas");
        // Optimizas rendimiento: Como la edad es < 21, el código jamás debería consultar al repositorio
        verifyNoInteractions(repoLicencia); 
    }

    // =========================================================================
    // CAMINO 2: Entre 17 y 20 años -> Solo A y B
    // =========================================================================
    @Test
    public void testObtenerCategoriasHabilitadas_Entre17y20_RetornaSoloAyB() {
        // Arrange: Persona de 19 años
        Titular titular = new Titular();
        titular.setId(99L);
        titular.setFechaNacimiento(LocalDate.now().minusYears(19));
        
        Licencia licencia = new Licencia();
        licencia.setTitular(titular);

        // Act
        List<String> resultado = licenciaService.obtenerCategoriasHabilitadas(licencia);

        // Assert
        assertEquals(2, resultado.size(), "Debería retornar exactamente 2 categorías");
        assertTrue(resultado.contains("A"), "Debería incluir la categoría A");
        assertTrue(resultado.contains("B"), "Debería incluir la categoría B");
        // Tampoco debería interactuar con el repo porque la edad es menor a 21
        verifyNoInteractions(repoLicencia);
    }

    // =========================================================================
    // CAMINO 3: Edad profesional (21-65) CON Experiencia -> A, B, C, D y E
    // =========================================================================
    @Test
    public void testObtenerCategoriasHabilitadas_EdadProfesional_ConExperiencia_RetornaTodas() {
        // Arrange: Persona de 30 años
        Titular titular = new Titular();
        titular.setId(99L);
        titular.setFechaNacimiento(LocalDate.now().minusYears(30));
        
        Licencia licencia = new Licencia();
        licencia.setTitular(titular);

        // Mock: Forzamos a que el repositorio confirme que SÍ tiene experiencia previa con B
        when(repoLicencia.tieneExperienciaConLicenciaB(eq(99L), any(LocalDate.class)))
                .thenReturn(true);

        // Act
        List<String> resultado = licenciaService.obtenerCategoriasHabilitadas(licencia);

        // Assert
        assertEquals(5, resultado.size(), "Debería retornar las 5 categorías (A, B, C, D, E)");
        assertTrue(resultado.containsAll(List.of("A", "B", "C", "D", "E")));
        verify(repoLicencia, times(1)).tieneExperienciaConLicenciaB(eq(99L), any(LocalDate.class));
    }

    // =========================================================================
    // CAMINO 4: Edad profesional (21-65) SIN Experiencia -> Solo A y B
    // =========================================================================
    @Test
    public void testObtenerCategoriasHabilitadas_EdadProfesional_SinExperiencia_RetornaSoloAyB() {
        // Arrange: Persona de 30 años
        Titular titular = new Titular();
        titular.setId(99L);
        titular.setFechaNacimiento(LocalDate.now().minusYears(30));
        
        Licencia licencia = new Licencia();
        licencia.setTitular(titular);

        // Mock: El repositorio dice que NO tiene experiencia previa
        when(repoLicencia.tieneExperienciaConLicenciaB(eq(99L), any(LocalDate.class)))
                .thenReturn(false);

        // Act
        List<String> resultado = licenciaService.obtenerCategoriasHabilitadas(licencia);

        // Assert
        assertEquals(2, resultado.size(), "Solo debería retornar 2 categorías al no tener experiencia");
        assertTrue(resultado.contains("A"));
        assertTrue(resultado.contains("B"));
        verify(repoLicencia, times(1)).tieneExperienciaConLicenciaB(eq(99L), any(LocalDate.class));
    }

    // =========================================================================
    // CAMINO EXTRA (Límite): Mayor de 65 años -> Solo A y B
    // =========================================================================
    @Test
    public void testObtenerCategoriasHabilitadas_MayorDe65_RetornaSoloAyB() {
        // Arrange: Persona de 68 años (edad >= 17 es true, pero edad <= 65 es false)
        Titular titular = new Titular();
        titular.setId(99L);
        titular.setFechaNacimiento(LocalDate.now().minusYears(68));
        
        Licencia licencia = new Licencia();
        licencia.setTitular(titular);

        // Act
        List<String> resultado = licenciaService.obtenerCategoriasHabilitadas(licencia);

        // Assert
        assertEquals(2, resultado.size());
        assertTrue(resultado.contains("A"));
        assertTrue(resultado.contains("B"));
        // Al tener 68, el segundo bloque 'if' da false en la edad y no llama al repo
        verifyNoInteractions(repoLicencia);
    }
}
