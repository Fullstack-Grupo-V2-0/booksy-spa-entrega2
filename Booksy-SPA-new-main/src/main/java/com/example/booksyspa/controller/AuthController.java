package com.example.booksyspa.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import com.example.booksyspa.dto.LoginRequest;
import com.example.booksyspa.dto.RecuperarPasswordRequest;
import com.example.booksyspa.dto.RegistroRequest;
import com.example.booksyspa.integration.AuthClient;

import io.swagger.v3.oas.annotations.Operation;
import tools.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v2/auth")
@CrossOrigin("*")

@Tag(name = "Autenticación", description = "Endpoints encargados de la autenticación de usuarios mediante credenciales y generacións de tokens JWT.")
public class AuthController {

    private static final ObjectMapper JSON = new ObjectMapper();

    private static final Map<String, Object> SERVICIO_NO_DISPONIBLE =
            Map.of("mensaje", "El servicio de usuarios no está disponible");

    @Autowired
    private AuthClient authClient;

    @Operation(summary = "Iniciar sesión", description = "Reenvía las credenciales a ms-usuarios y retorna el token JWT junto al nombre, email y rol.")
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        try {
            Map<String, Object> authResponse = authClient.login(
                    loginRequest.getEmail(),
                    loginRequest.getPassword());
            return ResponseEntity.ok(authResponse);
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(SERVICIO_NO_DISPONIBLE);
        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body(Map.of("mensaje", "Credenciales inválidas"));
        }
    }

    @Operation(summary = "Registrar usuario", description = "Reenvía los datos a ms-usuarios, que crea el usuario con rol CLIENTE.")
    @PostMapping("/registro")
    public ResponseEntity<?> registro(@RequestBody RegistroRequest registro) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(authClient.registrar(registro));
        } catch (HttpClientErrorException e) {
            return reenviarError(e);
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(SERVICIO_NO_DISPONIBLE);
        }
    }

    @Operation(summary = "Recuperar contraseña", description = "Reenvía el email y la nueva contraseña a ms-usuarios para reemplazarla.")
    @PostMapping("/recuperar-password")
    public ResponseEntity<?> recuperarPassword(@RequestBody RecuperarPasswordRequest recuperar) {
        try {
            return ResponseEntity.ok(authClient.recuperarPassword(recuperar));
        } catch (HttpClientErrorException e) {
            return reenviarError(e);
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(SERVICIO_NO_DISPONIBLE);
        }
    }

    // Devuelve al frontend el mismo status y cuerpo que respondió ms-usuarios.
    private ResponseEntity<?> reenviarError(HttpClientErrorException e) {
        String texto = e.getResponseBodyAsString();
        Object cuerpo;
        try {
            cuerpo = JSON.readValue(texto, Map.class);
        } catch (RuntimeException noEsJson) {
            // ms-usuarios a veces responde texto plano (ej. su ControllerAdvice de RuntimeException)
            cuerpo = Map.of("mensaje", texto.isBlank() ? "Error en el servicio de usuarios" : texto);
        }
        return ResponseEntity.status(e.getStatusCode()).body(cuerpo);
    }
}
