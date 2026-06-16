package com.metodosagiles.licencias_conducir.services;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.metodosagiles.licencias_conducir.model.Usuario;
import com.metodosagiles.licencias_conducir.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario altaUsuario(Usuario usuario) {

        validarCamposObligatorios(usuario);
        validarUsuarioDuplicado(usuario);

        // Encriptar la contraseña antes de guardar
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));

        return usuarioRepository.save(usuario);
    }

    private void validarCamposObligatorios(Usuario usuario) {

        if (usuario.getTipoDocumento() == null) {
            throw new IllegalArgumentException("El tipo de documento es obligatorio");
        }

        if (usuario.getNumeroDocumento() == null ||
                usuario.getNumeroDocumento().trim().isEmpty()) {
            throw new IllegalArgumentException("El número de documento es obligatorio");
        }

        if (usuario.getApellido() == null ||
                usuario.getApellido().trim().isEmpty()) {
            throw new IllegalArgumentException("El apellido es obligatorio");
        }

        if (usuario.getNombre() == null ||
                usuario.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }

        if (usuario.getFechaNacimiento() == null) {
            throw new IllegalArgumentException("La fecha de nacimiento es obligatoria");
        }

        if (usuario.getRol() == null) {
            throw new IllegalArgumentException("El rol es obligatorio");
        }

        if (usuario.getPassword() == null ||
                usuario.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("La contraseña es obligatoria");
        }
    }

    private void validarUsuarioDuplicado(Usuario usuario) {

        boolean existe = usuarioRepository
                .existsByTipoDocumentoAndNumeroDocumento(
                        usuario.getTipoDocumento(),
                        usuario.getNumeroDocumento());

        if (existe) {
            throw new IllegalArgumentException(
                    "Ya existe un usuario con ese tipo y número de documento");
        }
    }
}