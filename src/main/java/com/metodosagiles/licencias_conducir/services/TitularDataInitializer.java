package com.metodosagiles.licencias_conducir.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.metodosagiles.licencias_conducir.model.Licencia;
import com.metodosagiles.licencias_conducir.model.Titular;
import com.metodosagiles.licencias_conducir.repository.LicenciaRepository;
import com.metodosagiles.licencias_conducir.repository.TitularRepository;

@Component
@Order(2)
public class TitularDataInitializer implements ApplicationRunner {

    private final TitularRepository titularRepository;
    private final LicenciaRepository licenciaRepository;

    public TitularDataInitializer(TitularRepository titularRepository, LicenciaRepository licenciaRepository) {
        this.titularRepository = titularRepository;
        this.licenciaRepository = licenciaRepository;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // Lucas Rodriguez — 25 años, tiene licencia B emitida hace 2 años => habilita A, B, C, D, E
        Titular lucas = crearTitularSiNoExiste("DNI", "35100001", "Rodriguez", "Lucas",
                LocalDate.of(2001, 1, 15), "Av. Corrientes 1234, CABA", "A", "pos", true);
        if (licenciaRepository.findByTitularId(lucas.getId()).isEmpty()) {
            crearLicencia(lucas, List.of("B"), LocalDate.of(2024, 1, 1), LocalDate.of(2029, 1, 1));
        }

        // Ana Gonzalez — 25 años, sin licencias => habilita A, B
        crearTitularSiNoExiste("DNI", "35100002", "Gonzalez", "Ana",
                LocalDate.of(2001, 3, 20), "San Martín 456, Rosario", "O", "neg", false);

        // Mateo Diaz — 19 años, sin licencias => habilita A, B (menor de 21, no C/D/E)
        crearTitularSiNoExiste("DNI", "35100003", "Diaz", "Mateo",
                LocalDate.of(2007, 5, 10), "Belgrano 789, Córdoba", "B", "pos", false);

        // Roberto Fernandez — 67 años, tiene licencia B pero supera los 65 => habilita solo A, B
        Titular roberto = crearTitularSiNoExiste("DNI", "35100004", "Fernandez", "Roberto",
                LocalDate.of(1958, 11, 20), "Las Heras 321, Mendoza", "AB", "pos", true);
        if (licenciaRepository.findByTitularId(roberto.getId()).isEmpty()) {
            crearLicencia(roberto, List.of("B"), LocalDate.of(2024, 1, 1), LocalDate.of(2027, 1, 1));
        }

        // Sofia Torres — 30 años, sin experiencia clase B => habilita A, B (no C/D/E sin B previa)
        crearTitularSiNoExiste("DNI", "35100005", "Torres", "Sofia",
                LocalDate.of(1995, 8, 5), "Rivadavia 654, La Plata", "O", "pos", false);
    }

    private Titular crearTitularSiNoExiste(String tipoDoc, String numDoc,
            String apellido, String nombre, LocalDate fechaNacimiento,
            String direccion, String grupoSanguineo, String factorRh, boolean donante) {
        return titularRepository.findByTipoDocumentoAndNumeroDocumento(tipoDoc, numDoc)
                .orElseGet(() -> {
                    Titular t = new Titular();
                    t.setTipoDocumento(tipoDoc);
                    t.setNumeroDocumento(numDoc);
                    t.setApellido(apellido);
                    t.setNombre(nombre);
                    t.setFechaNacimiento(fechaNacimiento);
                    t.setDireccion(direccion);
                    t.setGrupoSanguineo(grupoSanguineo);
                    t.setFactorRh(factorRh);
                    t.setDonanteOrganos(donante);
                    t.setAdminUser("12345678");
                    t.setTransactionDate(LocalDateTime.now());
                    t.setClasesSolicitadas(Set.of());
                    Titular saved = titularRepository.save(t);
                    System.out.println("✓ Titular creado: " + nombre + " " + apellido + " (" + numDoc + ")");
                    return saved;
                });
    }

    private void crearLicencia(Titular titular, List<String> categorias,
            LocalDate fechaEmision, LocalDate fechaVencimiento) {
        Licencia licencia = new Licencia();
        licencia.setTitular(titular);
        licencia.setCategoria(categorias);
        licencia.setFechaEmision(fechaEmision);
        licencia.setFechaVencimiento(fechaVencimiento);
        licencia.setEstado("VIGENTE");
        licencia.setAdminUser("12345678");
        licencia.setTransactionDate(LocalDateTime.of(fechaEmision.getYear(),
                fechaEmision.getMonth(), fechaEmision.getDayOfMonth(), 10, 0));
        licenciaRepository.save(licencia);
        System.out.println("✓ Licencia " + categorias + " creada para: " + titular.getNombre());
    }
}
