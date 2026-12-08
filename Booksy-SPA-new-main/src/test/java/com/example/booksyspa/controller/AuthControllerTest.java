package com.example.booksyspa.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import com.example.booksyspa.dto.RecuperarPasswordRequest;
import com.example.booksyspa.dto.RegistroRequest;
import com.example.booksyspa.integration.AuthClient;

@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {

    @Mock
    private AuthClient authClient;

    @InjectMocks
    private AuthController authController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(authController).build();
    }

    private HttpClientErrorException errorDeUsuarios(HttpStatus status, String json) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpClientErrorException e = HttpClientErrorException.create(
                status, status.getReasonPhrase(), headers, json.getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8);
        return e;
    }

    @Test
    public void testLogin_retornaNombre() throws Exception {
        when(authClient.login("ana@test.cl", "abcd")).thenReturn(Map.of(
                "token", "t", "tipo", "Bearer", "nombre", "Ana", "email", "ana@test.cl", "rol", "CLIENTE"));

        mockMvc.perform(post("/api/v2/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ana@test.cl\",\"password\":\"abcd\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Ana"));
    }

    @Test
    public void testLogin_servicioCaido() throws Exception {
        when(authClient.login(any(), any())).thenThrow(new ResourceAccessException("Connection refused"));

        mockMvc.perform(post("/api/v2/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ana@test.cl\",\"password\":\"abcd\"}"))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    public void testRegistro_exitoso() throws Exception {
        when(authClient.registrar(any(RegistroRequest.class))).thenReturn(Map.of(
                "idUsuario", 5, "nombre", "Ana", "email", "ana@test.cl", "rol", "CLIENTE"));

        mockMvc.perform(post("/api/v2/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Ana\",\"email\":\"ana@test.cl\",\"password\":\"abcd\",\"confirmarPassword\":\"abcd\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idUsuario").value(5))
                .andExpect(jsonPath("$.rol").value("CLIENTE"));
    }

    @Test
    public void testRegistro_reenviaErrorDeUsuarios() throws Exception {
        when(authClient.registrar(any(RegistroRequest.class))).thenThrow(
                errorDeUsuarios(HttpStatus.CONFLICT, "{\"mensaje\":\"Ya existe un usuario con ese email\"}"));

        mockMvc.perform(post("/api/v2/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Ana\",\"email\":\"ana@test.cl\",\"password\":\"abcd\",\"confirmarPassword\":\"abcd\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("Ya existe un usuario con ese email"));
    }

    @Test
    public void testRecuperarPassword_exitoso() throws Exception {
        when(authClient.recuperarPassword(any(RecuperarPasswordRequest.class)))
                .thenReturn(Map.of("mensaje", "Contraseña actualizada correctamente"));

        mockMvc.perform(post("/api/v2/auth/recuperar-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ana@test.cl\",\"password\":\"nueva\",\"confirmarPassword\":\"nueva\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").value("Contraseña actualizada correctamente"));
    }

    @Test
    public void testRecuperarPassword_reenviaNoEncontrado() throws Exception {
        when(authClient.recuperarPassword(any(RecuperarPasswordRequest.class))).thenThrow(
                errorDeUsuarios(HttpStatus.NOT_FOUND, "{\"mensaje\":\"No existe un usuario con ese email\"}"));

        mockMvc.perform(post("/api/v2/auth/recuperar-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"x@test.cl\",\"password\":\"nueva\",\"confirmarPassword\":\"nueva\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("No existe un usuario con ese email"));
    }
}
