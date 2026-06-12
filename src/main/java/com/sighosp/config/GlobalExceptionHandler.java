package com.sighosp.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Manejador global de excepciones – SIGHOSP.
 *
 * Sprint 1: Estandariza los mensajes de error para el frontend.
 * - Errores de validación (F-02: validación en tiempo real)
 * - Credenciales inválidas (F-01: mensaje de error en Login)
 * - Acceso denegado (F-07: protección de rutas)
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Errores de validación de Bean Validation (@Valid).
     * Retorna un mapa con el campo y el mensaje de error.
     * El frontend usa esto para la validación en tiempo real del formulario de registro.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(
            MethodArgumentNotValidException ex) {

        Map<String, String> erroresCampos = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String campo = ((FieldError) error).getField();
            String mensaje = error.getDefaultMessage();
            erroresCampos.put(campo, mensaje);
        });

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("error", "Error de validación");
        respuesta.put("campos", erroresCampos);
        respuesta.put("timestamp", LocalDateTime.now().toString());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(respuesta);
    }

    /**
     * Credenciales incorrectas (F-01 – Pantalla Login).
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, Object>> handleBadCredentials(BadCredentialsException ex) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of(
                    "error", "Credenciales inválidas",
                    "mensaje", "El correo o la contraseña son incorrectos.",
                    "timestamp", LocalDateTime.now().toString()
                ));
    }

    /**
     * No autenticado – intentó acceder a un recurso protegido sin JWT (F-07).
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, Object>> handleAuthException(AuthenticationException ex) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of(
                    "error", "No autenticado",
                    "mensaje", "Debes iniciar sesión para acceder a este recurso.",
                    "timestamp", LocalDateTime.now().toString()
                ));
    }

    /**
     * Acceso denegado – el usuario está autenticado pero no tiene el rol requerido (F-03).
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(AccessDeniedException ex) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(Map.of(
                    "error", "Acceso denegado",
                    "mensaje", "No tienes permiso para acceder a este recurso.",
                    "timestamp", LocalDateTime.now().toString()
                ));
    }

    /**
     * Argumento ilegal (correo o documento duplicado en registro).
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of(
                    "error", "Datos inválidos",
                    "mensaje", ex.getMessage(),
                    "timestamp", LocalDateTime.now().toString()
                ));
    }

    /**
     * Catch-all para errores no manejados.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericError(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                    "error", "Error interno del servidor",
                    "mensaje", "Ocurrió un error inesperado. Contacta al administrador.",
                    "timestamp", LocalDateTime.now().toString()
                ));
    }
}
