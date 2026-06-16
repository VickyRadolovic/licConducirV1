package com.metodosagiles.licencias_conducir.services;

import java.time.LocalDate;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.metodosagiles.licencias_conducir.model.RolUsuario;
import com.metodosagiles.licencias_conducir.model.TipoDocumento;
import com.metodosagiles.licencias_conducir.model.Usuario;
import com.metodosagiles.licencias_conducir.repository.UsuarioRepository;

@Component
public class UsuarioDataInitializer implements ApplicationRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioDataInitializer(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        initializeAdminUser();
    }

    private void initializeAdminUser() {
        String numeroDocumentoAdmin = "12345678";
        
        // Verificar si el usuario ADMIN ya existe
        if (usuarioRepository.findByNumeroDocumento(numeroDocumentoAdmin).isPresent()) {
            System.out.println("Usuario ADMIN ya existe en la base de datos");
            return;
        }

        // Crear usuario ADMIN por defecto
        Usuario adminUser = new Usuario(
                TipoDocumento.DNI,
                numeroDocumentoAdmin,
                "admin",
                "admin",
                LocalDate.of(2004, 5, 20),
                RolUsuario.ADMIN,
                passwordEncoder.encode("admin123")
        );

        usuarioRepository.save(adminUser);
        System.out.println("✓ Usuario ADMIN creado exitosamente");
        System.out.println("  - Número de documento: 12345678");
        System.out.println("  - Contraseña: admin123");
        System.out.println("  - Rol: ADMIN");
    }
}
