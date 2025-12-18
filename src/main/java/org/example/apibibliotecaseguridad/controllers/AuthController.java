package org.example.apibibliotecaseguridad.controllers;

import org.example.apibibliotecaseguridad.dto.LoginRequest;
import org.example.apibibliotecaseguridad.dto.RegisterRequest;
import org.example.apibibliotecaseguridad.entities.Usuario;
import org.example.apibibliotecaseguridad.repositories.UsuarioRepository;
import org.example.apibibliotecaseguridad.services.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.example.apibibliotecaseguridad.dto.UsuarioPerfilDTO;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            // Autenticar al usuario con email y password
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.email(), loginRequest.password())
            );

            // Si las credenciales son correctas, generar token
            String token = jwtService.generateToken(authentication);
            return ResponseEntity.ok(Map.of("token", token));

        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Credenciales incorrectas"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error en el servidor"));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest registerRequest) {
        try {
            // Verificar si el email ya existe
            if (usuarioRepository.findByEmail(registerRequest.email()).isPresent()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("error", "El email ya está registrado"));
            }

            // Crear nuevo usuario
            Usuario usuario = new Usuario();
            usuario.setEmail(registerRequest.email());
            usuario.setPassword(passwordEncoder.encode(registerRequest.password()));  // Cifrar password
            usuario.setRoles("ROLE_USER");  // Rol por defecto
            usuario.setEnabled(true);

            usuarioRepository.save(usuario);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("message", "Usuario registrado correctamente"));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error al registrar usuario"));
        }
    }
    //consultar datos del usuario ----------------------------------------
    @GetMapping("/perfil")
    //utilizamos un dto
    public ResponseEntity<UsuarioPerfilDTO> perfil(Authentication authentication) {
        //se valida automaticamente el token de la cabecera
        //a partir del token sacamos el email del usuario que utilizaremos en la consulta
        Jwt jwt = (Jwt) authentication.getPrincipal();
        String email = jwt.getClaimAsString("sub");

        //utilizamos un jpa para buscar usuario por email
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        //delvolvemos la respuesta mediante un dto y asi no mostramos la contraseña
        UsuarioPerfilDTO dto = new UsuarioPerfilDTO(
                usuario.getId(),
                usuario.getEmail(),
                usuario.getAuthorities().stream()
                        .map(a -> a.getAuthority())
                        .toList()
        );

        return ResponseEntity.ok(dto);
    }
}