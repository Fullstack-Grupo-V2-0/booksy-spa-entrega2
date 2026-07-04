package com.example.msusuarios.controller;


import com.example.msusuarios.dto.LoginRequest;
import com.example.msusuarios.model.Usuario;
import com.example.msusuarios.repository.UsuarioRepository;
import com.example.msusuarios.security.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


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


    @Autowired
    private UsuarioRepository usuarioRepository;


    @Autowired
    private JwtUtil jwtUtil;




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
            !optUsuario.get().getPassword().equals(request.getPassword())) {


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
                "email", u.getEmail(),
                "rol", u.getRol()
        ));
    }
}
