package com.example.msusuarios.controller;


import com.example.msusuarios.dto.LoginRequest;
import com.example.msusuarios.dto.RecuperarPasswordRequest;
import com.example.msusuarios.dto.RegistroRequest;
import com.example.msusuarios.exception.ResourceNotFoundException;
import com.example.msusuarios.model.Usuario;
import com.example.msusuarios.repository.UsuarioRepository;
import com.example.msusuarios.security.JwtUtil;
import com.example.msusuarios.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Map;
import java.util.Optional;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;


import io.swagger.v3.oas.annotations.media.Content;




@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin("*")




@Tag(
    name = "Autenticación",
    description = "Endpoints encargados de la autenticación de usuarios mediante credenciales y generación de tokens JWT."
)
public class AuthController {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();


    @Autowired
    private UsuarioRepository usuarioRepository;


    @Autowired
    private JwtUtil jwtUtil;


    @Autowired
    private UsuarioService usuarioService;




    @Operation(
        summary = "Iniciar sesión",
        description = "Valida las credenciales del usuario (email y contraseña) y genera un token JWT si la autenticación es exitosa."
    )


   
    @ApiResponses(value = {


        @ApiResponse(
            responseCode = "200",
            description = "Inicio de sesión exitoso. Se genera y retorna un token JWT."
        ),


        @ApiResponse(
            responseCode = "401",
            description = "Credenciales inválidas. El email o la contraseña no coinciden.",
            content = @Content
        ),


        @ApiResponse(
            responseCode = "400",
            description = "Solicitud inválida. Datos de login incompletos o mal formados.",
            content = @Content
        )
    })




    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {


        log.info("POST /api/v1/auth/login - email={}", request.getEmail());


        Optional<Usuario> optUsuario = usuarioRepository.findByEmail(request.getEmail());


       
        if (optUsuario.isEmpty() ||
            !encoder.matches(request.getPassword(), optUsuario.get().getPassword())) {


            log.warn("Login fallido para email={}", request.getEmail());


            return ResponseEntity.status(401)
                    .body(Map.of("mensaje", "Credenciales inválidas"));
        }


        Usuario u = optUsuario.get();


       
        String token = jwtUtil.generateToken(u.getEmail(), u.getRol());


        log.info("Login exitoso para email={}", u.getEmail());


       
        return ResponseEntity.ok(Map.of(
                "token", token,
                "tipo", "Bearer",
                "nombre", u.getNombre(),
                "email", u.getEmail(),
                "rol", u.getRol()
        ));
    }


    @Operation(
        summary = "Registrar usuario",
        description = "Crea un nuevo usuario con rol CLIENTE. Endpoint público, no requiere token."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Usuario creado correctamente."),
        @ApiResponse(responseCode = "400", description = "Datos inválidos o las contraseñas no coinciden.", content = @Content),
        @ApiResponse(responseCode = "409", description = "Ya existe un usuario con ese email.", content = @Content)
    })
    @PostMapping("/registro")
    public ResponseEntity<?> registro(@Valid @RequestBody RegistroRequest request) {

        log.info("POST /api/v1/auth/registro - email={}", request.getEmail());

        if (!request.getPassword().equals(request.getConfirmarPassword())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", "Las contraseñas no coinciden"));
        }

        Usuario nuevo = new Usuario();
        nuevo.setNombre(request.getNombre());
        nuevo.setEmail(request.getEmail());
        nuevo.setPassword(request.getPassword());
        nuevo.setRol("CLIENTE");
        nuevo.setActivo(1);

        Usuario creado;
        try {
            creado = usuarioService.saveUsuario(nuevo);
        } catch (RuntimeException e) {
            log.warn("Registro fallido para email={}: {}", request.getEmail(), e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("mensaje", "Ya existe un usuario con ese email"));
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "idUsuario", creado.getIdUsuario(),
                "nombre", creado.getNombre(),
                "email", creado.getEmail(),
                "rol", creado.getRol()
        ));
    }


    @Operation(
        summary = "Recuperar contraseña",
        description = "Requiere el correo y la contraseña actual del titular."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Contraseña actualizada."),
        @ApiResponse(responseCode = "400", description = "Datos inválidos o las contraseñas no coinciden.", content = @Content),
        @ApiResponse(responseCode = "401", description = "Credenciales inválidas.", content = @Content)
    })
    @PostMapping("/recuperar-password")
    public ResponseEntity<?> recuperarPassword(@Valid @RequestBody RecuperarPasswordRequest request) {

        log.info("POST /api/v1/auth/recuperar-password - email={}", request.getEmail());

        if (!request.getPassword().equals(request.getConfirmarPassword())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mensaje", "Las contraseñas no coinciden"));
        }

        try {
            usuarioService.cambiarPassword(request.getEmail(), request.getPasswordActual(), request.getPassword());
        } catch (ResourceNotFoundException | org.springframework.security.authentication.BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("mensaje", "Credenciales inválidas"));
        }

        return ResponseEntity.ok(Map.of("mensaje", "Contraseña actualizada correctamente"));
    }
}
