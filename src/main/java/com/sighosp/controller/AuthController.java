package com.sighosp.controller;

import com.sighosp.dto.AuthDtos;
import com.sighosp.entity.Role;
import com.sighosp.entity.Usuario;
import com.sighosp.security.JwtService;
import com.sighosp.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Controlador de Autenticación – SIGHOSP ClinicalCare S.A.S.
 *
 * Sprint 1:
 * - F-01: POST /api/auth/login       → Login con validación + JWT
 * - F-02: POST /api/auth/registro    → Registro de nuevo usuario
 * - F-03: El JWT contiene el rol para RBAC en el frontend
 * - GET  /api/auth/perfil            → Datos del usuario autenticado (Navbar)
 * - GET  /api/auth/roles             → Lista de roles disponibles (formulario de registro)
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioService usuarioService;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtService jwtService,
                          UsuarioService usuarioService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usuarioService = usuarioService;
    }

    /**
     * F-01 – Pantalla Login.
     * POST /api/auth/login
     * Body: { "correo": "...", "password": "..." }
     *
     * Respuesta exitosa: JWT + datos básicos del usuario para el frontend.
     * Respuesta fallida: 401 con mensaje de error (Pantalla Login: "credenciales inválidas").
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody AuthDtos.LoginRequest request) {
        try {
            // Autenticar con Spring Security (valida correo + contraseña)
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getCorreo().toLowerCase().trim(),
                            request.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Obtener el usuario autenticado
            Usuario usuario = (Usuario) authentication.getPrincipal();

            // Generar JWT con el rol incluido
            String jwt = jwtService.generarToken(usuario);

            AuthDtos.LoginResponse response = new AuthDtos.LoginResponse(
                    jwt,
                    usuario.getId(),
                    usuario.getNombreCompleto(),
                    usuario.getCorreo(),
                    usuario.getRol(),
                    usuario.getAvatarUrl()
            );

            return ResponseEntity.ok(response);

        } catch (BadCredentialsException e) {
            // Pantalla Login: "mensaje de error para credenciales inválidas"
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                        "error", "Credenciales inválidas",
                        "mensaje", "El correo o la contraseña son incorrectos. Verifica tus datos.",
                        "timestamp", LocalDateTime.now().toString()
                    ));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                        "error", "Error de autenticación",
                        "mensaje", "Ocurrió un error al procesar tu solicitud.",
                        "timestamp", LocalDateTime.now().toString()
                    ));
        }
    }

    /**
     * F-02 – Pantalla Registro de Usuario.
     * POST /api/auth/registro
     * Body: { nombre, tipoDocumento, numeroDocumento, correo, telefono, rol, password }
     *
     * Valida todos los campos en tiempo real (Bean Validation con @Valid).
     * Retorna 201 si el registro fue exitoso, o 400 con los errores de validación.
     */
    @PostMapping("/registro")
    public ResponseEntity<?> registro(@Valid @RequestBody AuthDtos.RegistroRequest request) {
        try {
            Usuario nuevoUsuario = usuarioService.registrarUsuario(request);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(Map.of(
                        "mensaje", "Usuario registrado exitosamente. Ya puedes iniciar sesión.",
                        "exito", true,
                        "id", nuevoUsuario.getId(),
                        "correo", nuevoUsuario.getCorreo(),
                        "rol", nuevoUsuario.getRol()
                    ));

        } catch (IllegalArgumentException e) {
            // Correo o documento ya registrados
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of(
                        "error", "Datos duplicados",
                        "mensaje", e.getMessage(),
                        "exito", false
                    ));
        }
    }

    /**
     * Obtiene el perfil del usuario autenticado.
     * GET /api/auth/perfil
     * Usado por el Navbar para mostrar nombre y avatar del usuario.
     * Sprint 1 – Navbar y Menú Lateral: "avatar y nombre de usuario"
     */
    @GetMapping("/perfil")
    public ResponseEntity<?> obtenerPerfil() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String correo = auth.getName();

        Usuario usuario = usuarioService.obtenerPerfilPorCorreo(correo);

        AuthDtos.UsuarioPerfil perfil = new AuthDtos.UsuarioPerfil();
        perfil.setId(usuario.getId());
        perfil.setNombreCompleto(usuario.getNombreCompleto());
        perfil.setCorreo(usuario.getCorreo());
        perfil.setTelefono(usuario.getTelefono());
        perfil.setRol(usuario.getRol());
        perfil.setAvatarUrl(usuario.getAvatarUrl());
        perfil.setFechaRegistro(usuario.getFechaRegistro() != null
                ? usuario.getFechaRegistro().toString() : null);

        return ResponseEntity.ok(perfil);
    }

    /**
     * Lista los roles disponibles para el formulario de registro.
     * GET /api/auth/roles
     * Ruta pública: el frontend la usa para poblar el selector de rol.
     */
    @GetMapping("/roles")
    public ResponseEntity<List<Map<String, String>>> listarRoles() {
        List<Map<String, String>> roles = Arrays.stream(Role.values())
                .map(rol -> Map.of(
                    "valor", rol.name(),
                    "etiqueta", formatearEtiquetaRol(rol)
                ))
                .toList();
        return ResponseEntity.ok(roles);
    }

    /** Logout – el cliente simplemente descarta el JWT. */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout() {
        // Con JWT stateless, el logout se maneja descartando el token en el cliente.
        // En producción: se puede implementar una lista negra de tokens (Redis).
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(Map.of(
            "mensaje", "Sesión cerrada exitosamente.",
            "exito", "true"
        ));
    }

    private String formatearEtiquetaRol(Role rol) {
        return switch (rol) {
            case PACIENTE -> "Paciente";
            case MEDICO -> "Médico Tratante";
            case ENFERMERO -> "Enfermero/a";
            case ADMINISTRATIVO -> "Personal Administrativo";
            case FARMACEUTICO -> "Farmacéutico";
            case LABORATORISTA -> "Laboratorista";
            case AUDITOR_MEDICO -> "Auditor Médico";
            case ADMINISTRADOR -> "Administrador del Sistema";
        };
    }
}
