package com.sighosp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sighosp.dto.AuthDtos;
import com.sighosp.entity.Role;
import com.sighosp.entity.TipoDocumento;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.assertj.core.api.Assertions.*;

/**
 * Tests de integración Sprint 1 – Autenticación y Panel de Inicio.
 *
 * Definition of Done Sprint 1:
 * ✅ Login funcional con redirección por rol en el navegador
 * ✅ Registro de usuario guardando datos en la base de datos
 * ✅ Dashboards de Paciente y Médico visibles con datos de prueba
 * ✅ Menú lateral que cambia según el rol del usuario autenticado
 * ✅ Rutas protegidas: acceso denegado sin sesión activa
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Sprint 1 – Tests de Autenticación y Panel de Inicio")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ========================================
    // F-01: Login con validación
    // ========================================

    @Test
    @DisplayName("F-01 ✅ Login exitoso como PACIENTE devuelve JWT con rol")
    void loginPacienteExitoso() throws Exception {
        AuthDtos.LoginRequest request = new AuthDtos.LoginRequest();
        request.setCorreo("paciente@sighosp.com");
        request.setPassword("Paciente1!");

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.rol").value("PACIENTE"))
                .andExpect(jsonPath("$.nombreCompleto").isNotEmpty())
                .andDo(print())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        assertThat(responseBody).contains("PACIENTE");
    }

    @Test
    @DisplayName("F-01 ✅ Login exitoso como MEDICO devuelve JWT con rol MEDICO")
    void loginMedicoExitoso() throws Exception {
        AuthDtos.LoginRequest request = new AuthDtos.LoginRequest();
        request.setCorreo("medico@sighosp.com");
        request.setPassword("Medico123!");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.rol").value("MEDICO"));
    }

    @Test
    @DisplayName("F-01 ✅ Login con credenciales inválidas devuelve 401 con mensaje de error")
    void loginCredencialesInvalidas() throws Exception {
        AuthDtos.LoginRequest request = new AuthDtos.LoginRequest();
        request.setCorreo("paciente@sighosp.com");
        request.setPassword("contraseñaIncorrecta123");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Credenciales inválidas"))
                .andExpect(jsonPath("$.mensaje").isNotEmpty())
                .andDo(print());
    }

    @Test
    @DisplayName("F-01 ✅ Login con correo vacío devuelve 400 de validación")
    void loginCorreoVacio() throws Exception {
        String body = """
                { "correo": "", "password": "Paciente1!" }
                """;

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest());
    }

    // ========================================
    // F-02: Registro de nuevo usuario
    // ========================================

    @Test
    @DisplayName("F-02 ✅ Registro exitoso de nuevo paciente devuelve 201")
    void registroNuevoPaciente() throws Exception {
        AuthDtos.RegistroRequest request = new AuthDtos.RegistroRequest();
        request.setNombreCompleto("Valentina Morales Ruiz");
        request.setTipoDocumento(TipoDocumento.CC);
        request.setNumeroDocumento("1098000001");
        request.setCorreo("valentina.test@sighosp.com");
        request.setTelefono("3009876543");
        request.setRol(Role.PACIENTE);
        request.setPassword("Valenti1!");

        mockMvc.perform(post("/api/auth/registro")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.exito").value(true))
                .andExpect(jsonPath("$.correo").value("valentina.test@sighosp.com"))
                .andExpect(jsonPath("$.rol").value("PACIENTE"))
                .andDo(print());
    }

    @Test
    @DisplayName("F-02 ✅ Registro con correo duplicado devuelve 409")
    void registroCorreoDuplicado() throws Exception {
        AuthDtos.RegistroRequest request = new AuthDtos.RegistroRequest();
        request.setNombreCompleto("Duplicado Test");
        request.setTipoDocumento(TipoDocumento.CC);
        request.setNumeroDocumento("9999999999");
        request.setCorreo("paciente@sighosp.com"); // Ya existe
        request.setTelefono("3001111111");
        request.setRol(Role.PACIENTE);
        request.setPassword("Dupli123!");

        mockMvc.perform(post("/api/auth/registro")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.exito").value(false));
    }

    @Test
    @DisplayName("F-02 ✅ Registro con campos vacíos devuelve 400 con errores por campo")
    void registroCamposVacios() throws Exception {
        String body = """
                { "nombreCompleto": "", "correo": "no-es-email", "password": "123" }
                """;

        mockMvc.perform(post("/api/auth/registro")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos").isMap())
                .andDo(print());
    }

    // ========================================
    // F-04 & F-05: Dashboards por rol
    // ========================================

    @Test
    @DisplayName("F-04 ✅ Dashboard Paciente accesible con JWT de PACIENTE")
    void dashboardPacienteAccesible() throws Exception {
        String token = obtenerToken("paciente@sighosp.com", "Paciente1!");

        mockMvc.perform(get("/api/dashboard/paciente")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombrePaciente").isNotEmpty())
                .andExpect(jsonPath("$.proximaCita").isNotEmpty())
                .andExpect(jsonPath("$.medicamentosActivos").isArray())
                .andExpect(jsonPath("$.modulosMenu").isArray())
                .andDo(print());
    }

    @Test
    @DisplayName("F-05 ✅ Dashboard Médico accesible con JWT de MEDICO")
    void dashboardMedicoAccesible() throws Exception {
        String token = obtenerToken("medico@sighosp.com", "Medico123!");

        mockMvc.perform(get("/api/dashboard/medico")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreMedico").isNotEmpty())
                .andExpect(jsonPath("$.citasDelDia").isArray())
                .andExpect(jsonPath("$.alertasClinicas").isArray())
                .andExpect(jsonPath("$.pacientesEnEspera").isArray())
                .andDo(print());
    }

    // ========================================
    // F-07: Protección de rutas
    // ========================================

    @Test
    @DisplayName("F-07 ✅ Dashboard Médico rechaza JWT de PACIENTE con 403")
    void dashboardMedicoRechazaPaciente() throws Exception {
        String tokenPaciente = obtenerToken("paciente@sighosp.com", "Paciente1!");

        mockMvc.perform(get("/api/dashboard/medico")
                .header("Authorization", "Bearer " + tokenPaciente))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("F-07 ✅ Dashboard Paciente sin JWT devuelve 403/401")
    void dashboardSinToken() throws Exception {
        mockMvc.perform(get("/api/dashboard/paciente"))
                .andExpect(result ->
                    assertThat(result.getResponse().getStatus())
                        .isIn(401, 403));
    }

    @Test
    @DisplayName("F-07 ✅ Dashboard Paciente con JWT inválido devuelve 403/401")
    void dashboardTokenInvalido() throws Exception {
        mockMvc.perform(get("/api/dashboard/paciente")
                .header("Authorization", "Bearer token.invalido.aqui"))
                .andExpect(result ->
                    assertThat(result.getResponse().getStatus())
                        .isIn(401, 403));
    }

    // Roles disponibles (formulario de registro)
    @Test
    @DisplayName("GET /api/auth/roles es público y retorna lista de roles")
    void listarRolesPublico() throws Exception {
        mockMvc.perform(get("/api/auth/roles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].valor").isNotEmpty())
                .andExpect(jsonPath("$[0].etiqueta").isNotEmpty());
    }

    // Helper: obtener JWT para un usuario
    private String obtenerToken(String correo, String password) throws Exception {
        AuthDtos.LoginRequest request = new AuthDtos.LoginRequest();
        request.setCorreo(correo);
        request.setPassword(password);

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        return objectMapper.readTree(body).get("token").asText();
    }
}
