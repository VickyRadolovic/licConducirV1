package com.metodosagiles.licencias_conducir.services;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.metodosagiles.licencias_conducir.model.LicenciaPrecio;
import com.metodosagiles.licencias_conducir.repository.LicenciaPrecioRepository;

@Component
public class LicenciaPrecioDataInitializer implements CommandLineRunner {

    private final LicenciaPrecioRepository licenciaPrecioRepository;

    public LicenciaPrecioDataInitializer(
            LicenciaPrecioRepository licenciaPrecioRepository) {
        this.licenciaPrecioRepository = licenciaPrecioRepository;
    }

    @Override
    public void run(String... args) {
        guardarSiNoExiste("A", 5, 40.0);
        guardarSiNoExiste("A", 4, 30.0);
        guardarSiNoExiste("A", 3, 25.0);
        guardarSiNoExiste("A", 1, 20.0);

        guardarSiNoExiste("B", 5, 40.0);
        guardarSiNoExiste("B", 4, 30.0);
        guardarSiNoExiste("B", 3, 25.0);
        guardarSiNoExiste("B", 1, 20.0);

        guardarSiNoExiste("C", 5, 47.0);
        guardarSiNoExiste("C", 4, 35.0);
        guardarSiNoExiste("C", 3, 30.0);
        guardarSiNoExiste("C", 1, 23.0);

        guardarSiNoExiste("D", 5, 59.0);
        guardarSiNoExiste("D", 4, 44.0);
        guardarSiNoExiste("D", 3, 39.0);
        guardarSiNoExiste("D", 1, 29.0);

        guardarSiNoExiste("E", 5, 59.0);
        guardarSiNoExiste("E", 4, 44.0);
        guardarSiNoExiste("E", 3, 39.0);
        guardarSiNoExiste("E", 1, 29.0);

        guardarSiNoExiste("G", 5, 40.0);
        guardarSiNoExiste("G", 4, 30.0);
        guardarSiNoExiste("G", 3, 25.0);
        guardarSiNoExiste("G", 1, 20.0);
    }

    private void guardarSiNoExiste(
            String clase,
            Integer vigenciaAnios,
            Double precio) {

        licenciaPrecioRepository
                .findByClaseAndVigenciaAnios(
                        clase,
                        vigenciaAnios)
                .orElseGet(() ->
                        licenciaPrecioRepository.save(
                                new LicenciaPrecio(
                                        clase,
                                        vigenciaAnios,
                                        precio)));
    }
}
