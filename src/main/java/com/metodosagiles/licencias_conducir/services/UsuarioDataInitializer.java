package com.metodosagiles.licencias_conducir.services;

import java.time.LocalDate;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.metodosagiles.licencias_conducir.model.RolUsuario;
import com.metodosagiles.licencias_conducir.model.TipoDocumento;
import com.metodosagiles.licencias_conducir.model.Usuario;
import com.metodosagiles.licencias_conducir.repository.UsuarioRepository;

@Component
@Order(1)
public class UsuarioDataInitializer implements ApplicationRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioDataInitializer(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        crearUsuarioSiNoExiste("12345678", "Admin", "Sistema",
                LocalDate.of(1990, 1, 1), RolUsuario.ADMIN, "admin123");

        crearUsuarioSiNoExiste("87654321", "Inspector", "Prueba",
                LocalDate.of(1985, 6, 15), RolUsuario.INSPECTOR, "inspector123");
    }

    private void crearUsuarioSiNoExiste(String numeroDocumento, String nombre, String apellido,
            LocalDate fechaNacimiento, RolUsuario rol, String password) {
        if (usuarioRepository.findByNumeroDocumento(numeroDocumento).isPresent()) {
            return;
        }
        Usuario usuario = new Usuario(
                TipoDocumento.DNI,
                numeroDocumento,
                apellido,
                nombre,
                fechaNacimiento,
                rol,
                passwordEncoder.encode(password));
        usuarioRepository.save(usuario);
        System.out.println("✓ Usuario " + rol + " creado: " + numeroDocumento + " / " + password);
    }
}
