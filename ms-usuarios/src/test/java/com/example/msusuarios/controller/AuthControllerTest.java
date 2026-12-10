package com.example.msusuarios.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.msusuarios.model.Usuario;
import com.example.msusuarios.repository.UsuarioRepository;
import com.example.msusuarios.exception.ResourceNotFoundException;
import com.example.msusuarios.security.JwtUtil;
import com.example.msusuarios.service.UsuarioService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Map;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private UsuarioService usuarioService;

    @InjectMocks
    private AuthController authController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.findAndRegisterModules();

        mockMvc = MockMvcBuilders.standaloneSetup(authController).build();

        usuario = new Usuario();
        usuario.setIdUsuario(1);
        usuario.setNombre("Admin Test");
        usuario.setEmail("admin@test.cl");
        usuario.setPassword(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("1234"));
        usuario.setRol("ADMIN");
        usuario.setActivo(1);
    }

    @Test
    public void testLogin_exitoso() throws Exception {
        when(usuarioRepository.findByEmail("admin@test.cl")).thenReturn(Optional.of(usuario));
        when(jwtUtil.generateToken("admin@test.cl", "ADMIN")).thenReturn("token-simulado");

        String requestBody = objectMapper.writeValueAsString(
                Map.of("email", "admin@test.cl", "password", "1234"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token-simulado"))
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.nombre").value("Admin Test"))
                .andExpect(jsonPath("$.email").value("admin@test.cl"))
                .andExpect(jsonPath("$.rol").value("ADMIN"));
    }

    @Test
    public void testLogin_usuarioNoExiste() throws Exception {
        when(usuarioRepository.findByEmail("noexiste@test.cl")).thenReturn(Optional.empty());

        String requestBody = objectMapper.writeValueAsString(
                Map.of("email", "noexiste@test.cl", "password", "1234"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Credenciales inválidas"));
    }

    @Test
    public void testLogin_contrasenaIncorrecta() throws Exception {
        when(usuarioRepository.findByEmail("admin@test.cl")).thenReturn(Optional.of(usuario));

        String requestBody = objectMapper.writeValueAsString(
                Map.of("email", "admin@test.cl", "password", "incorrecta"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Credenciales inválidas"));
    }

    @Test
    public void testRegistro_exitoso() throws Exception {
        Usuario creado = new Usuario(5, "Ana Pérez", "ana@test.cl", "abcd", "CLIENTE", 1);
        when(usuarioService.saveUsuario(any(Usuario.class))).thenReturn(creado);

        String requestBody = objectMapper.writeValueAsString(Map.of(
                "nombre", "Ana Pérez", "email", "ana@test.cl",
                "password", "Clave#2024", "confirmarPassword", "Clave#2024"));

        mockMvc.perform(post("/api/v1/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idUsuario").value(5))
                .andExpect(jsonPath("$.nombre").value("Ana Pérez"))
                .andExpect(jsonPath("$.rol").value("CLIENTE"))
                .andExpect(jsonPath("$.password").doesNotExist());

        verify(usuarioService).saveUsuario(argThat(u -> "CLIENTE".equals(u.getRol())));
    }

    @Test
    public void testRegistro_contrasenasNoCoinciden() throws Exception {
        String requestBody = objectMapper.writeValueAsString(Map.of(
                "nombre", "Ana Pérez", "email", "ana@test.cl",
                "password", "Clave#2024", "confirmarPassword", "Clave#2025"));

        mockMvc.perform(post("/api/v1/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Las contraseñas no coinciden"));

        verify(usuarioService, never()).saveUsuario(any());
    }

    @Test
    public void testRegistro_passwordDebilRechazada() throws Exception {
        // Cada una incumple una regla: largo, mayúscula, número, carácter especial
        for (String debil : new String[] {"Ab#1", "clave#2024", "Clave#clave", "Clave2024"}) {
            String requestBody = objectMapper.writeValueAsString(Map.of(
                    "nombre", "Ana", "email", "ana@test.cl",
                    "password", debil, "confirmarPassword", debil));

            mockMvc.perform(post("/api/v1/auth/registro")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isBadRequest());
        }
        verify(usuarioService, never()).saveUsuario(any());
    }

    @Test
    public void testRegistro_emailMalFormadoRechazado() throws Exception {
        for (String email : new String[] {"ana@test", "ana..perez@test.cl", "ana@-test.cl", "ana@test.c", ".ana@test.cl"}) {
            String requestBody = objectMapper.writeValueAsString(Map.of(
                    "nombre", "Ana", "email", email,
                    "password", "Clave#2024", "confirmarPassword", "Clave#2024"));

            mockMvc.perform(post("/api/v1/auth/registro")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isBadRequest());
        }
        verify(usuarioService, never()).saveUsuario(any());
    }

    @Test
    public void testRecuperarPassword_passwordDebilRechazada() throws Exception {
        String requestBody = objectMapper.writeValueAsString(Map.of(
                "email", "admin@test.cl", "password", "nueva123", "confirmarPassword", "nueva123"));

        mockMvc.perform(post("/api/v1/auth/recuperar-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());

        verify(usuarioService, never()).cambiarPassword(any(), any(), any());
    }

    @Test
    public void testRegistro_emailDuplicado() throws Exception {
        when(usuarioService.saveUsuario(any(Usuario.class)))
                .thenThrow(new RuntimeException("Ya existe un usuario con el email: admin@test.cl"));

        String requestBody = objectMapper.writeValueAsString(Map.of(
                "nombre", "Otro", "email", "admin@test.cl",
                "password", "Clave#2024", "confirmarPassword", "Clave#2024"));

        mockMvc.perform(post("/api/v1/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("Ya existe un usuario con ese email"));
    }

    @Test
    public void testRecuperarPassword_exitoso() throws Exception {
        String requestBody = objectMapper.writeValueAsString(Map.of(
                "email", "admin@test.cl", "passwordActual", "1234", "password", "Nueva#2024", "confirmarPassword", "Nueva#2024"));

        mockMvc.perform(post("/api/v1/auth/recuperar-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Contraseña actualizada correctamente"));

        verify(usuarioService).cambiarPassword("admin@test.cl", "1234", "Nueva#2024");
    }

    @Test
    public void testRecuperarPassword_emailNoExiste() throws Exception {
        doThrow(new ResourceNotFoundException("no existe"))
                .when(usuarioService).cambiarPassword("noexiste@test.cl", "1234", "Nueva#2024");

        String requestBody = objectMapper.writeValueAsString(Map.of(
                "email", "noexiste@test.cl", "passwordActual", "1234", "password", "Nueva#2024", "confirmarPassword", "Nueva#2024"));

        mockMvc.perform(post("/api/v1/auth/recuperar-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Credenciales inválidas"));
    }

    @Test
    public void testRecuperarPassword_contrasenasNoCoinciden() throws Exception {
        String requestBody = objectMapper.writeValueAsString(Map.of(
                "email", "admin@test.cl", "passwordActual", "1234", "password", "Nueva#2024", "confirmarPassword", "Otra#2024"));

        mockMvc.perform(post("/api/v1/auth/recuperar-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").value("Las contraseñas no coinciden"));

        verify(usuarioService, never()).cambiarPassword(any(), any(), any());
    }
}
