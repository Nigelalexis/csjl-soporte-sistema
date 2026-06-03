package com.csjl.soporte.controller;

import com.csjl.soporte.dto.LoginRequestDto;
import com.csjl.soporte.model.*;
import com.csjl.soporte.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de integración para el módulo de Autenticación.
 * Usa H2 en memoria para no afectar la BD de desarrollo.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("AuthController - Pruebas de Integración")
class AuthControllerIntegrationTest {

    @Autowired MockMvc     mockMvc;
    @Autowired ObjectMapper mapper;
    @Autowired UsuarioRepository   usuarioRepo;
    @Autowired RolRepository       rolRepo;
    @Autowired PasswordEncoder     encoder;

    private static final String EMAIL    = "test.user@csjl.gob.pe";
    private static final String PASSWORD = "Test123!";

    @BeforeEach
    void setup() {
        Rol rol = rolRepo.findByNombre("USUARIO").orElseGet(() ->
            rolRepo.save(Rol.builder().nombre("USUARIO").descripcion("Usuario de prueba").build())
        );
        Usuario u = Usuario.builder()
                .nombres("Test").apellidos("User")
                .email(EMAIL)
                .password(encoder.encode(PASSWORD))
                .activo(true).rol(rol).build();
        usuarioRepo.save(u);
    }

    // ============================================================
    // IT-01: Login exitoso
    // ============================================================
    @Test
    @DisplayName("IT-01: Login con credenciales correctas retorna token JWT")
    void login_credencialesCorrectas_retornaToken() throws Exception {
        var body = new LoginRequestDto(EMAIL, PASSWORD);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(body)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.token").isNotEmpty())
            .andExpect(jsonPath("$.data.email").value(EMAIL))
            .andExpect(jsonPath("$.data.rol").value("USUARIO"));
    }

    // ============================================================
    // IT-02: Login con contraseña incorrecta
    // ============================================================
    @Test
    @DisplayName("IT-02: Login con contraseña incorrecta retorna 401")
    void login_contrasenaIncorrecta_retorna401() throws Exception {
        var body = new LoginRequestDto(EMAIL, "wrongpassword");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(body)))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.success").value(false));
    }

    // ============================================================
    // IT-03: Login con usuario inexistente
    // ============================================================
    @Test
    @DisplayName("IT-03: Login con email no registrado retorna error")
    void login_usuarioInexistente_retornaError() throws Exception {
        var body = new LoginRequestDto("noexiste@csjl.gob.pe", PASSWORD);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(body)))
            .andExpect(status().isUnauthorized());
    }

    // ============================================================
    // IT-04: Endpoint protegido sin token
    // ============================================================
    @Test
    @DisplayName("IT-04: Endpoint protegido sin token retorna 403")
    void endpointProtegido_sinToken_retorna403() throws Exception {
        mockMvc.perform(get("/api/tickets"))
            .andExpect(status().isForbidden());
    }
}
