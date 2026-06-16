package com.metodosagiles.licencias_conducir.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.metodosagiles.licencias_conducir.dto.ApiErrorResponse;
import com.metodosagiles.licencias_conducir.dto.LoginRequest;
import com.metodosagiles.licencias_conducir.dto.LoginResponse;
import com.metodosagiles.licencias_conducir.model.Usuario;
import com.metodosagiles.licencias_conducir.repository.UsuarioRepository;
import com.metodosagiles.licencias_conducir.services.UsuarioService;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;

    public UsuarioController(UsuarioService usuarioService,
            AuthenticationManager authenticationManager,
            UsuarioRepository usuarioRepository) {
        this.usuarioService = usuarioService;
        this.authenticationManager = authenticationManager;
        this.usuarioRepository = usuarioRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<?> registrarUsuario(@RequestBody Usuario usuario) {
        try {
            Usuario saved = usuarioService.altaUsuario(usuario);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (IllegalArgumentException e) {
            //Retornar un error con mensaje específico
            ApiErrorResponse error = new ApiErrorResponse("VALIDATION_ERROR", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
        
        
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            // Intentar autenticar
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getNumeroDocumento(),
                            loginRequest.getPassword()));

            // Si la autenticación fue exitosa, obtener los detalles del usuario
            Usuario usuario = usuarioRepository.findByNumeroDocumento(loginRequest.getNumeroDocumento())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            LoginResponse response = new LoginResponse(usuario, "Autenticación exitosa");
            return ResponseEntity.ok(response);

        } catch (AuthenticationException ex) {
            ApiErrorResponse error = new ApiErrorResponse("AUTH_FAILED", "Credenciales inválidas");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
        } catch (Exception ex) {
            ApiErrorResponse error = new ApiErrorResponse("ERROR", ex.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}
