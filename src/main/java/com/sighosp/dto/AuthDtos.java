package com.sighosp.dto;

import com.sighosp.entity.Role;
import com.sighosp.entity.TipoDocumento;
import jakarta.validation.constraints.*;
import lombok.Data;

// ======================================================
// Sprint 1 – DTOs de Autenticación y Registro
// ======================================================

/**
 * F-01 – Pantalla Login: datos enviados por el usuario al iniciar sesión.
 */
class LoginRequestDto {
    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Formato de correo inválido")
    private String correo;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
    private String password;

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}

/**
 * F-01 – Respuesta al login exitoso: contiene el JWT y los datos básicos del usuario.
 */
class LoginResponseDto {
    private String token;
    private String tipo = "Bearer";
    private Long id;
    private String nombreCompleto;
    private String correo;
    private Role rol;
    private String avatarUrl;

    public LoginResponseDto() {}
    public LoginResponseDto(String token, Long id, String nombreCompleto,
                            String correo, Role rol, String avatarUrl) {
        this.token = token;
        this.id = id;
        this.nombreCompleto = nombreCompleto;
        this.correo = correo;
        this.rol = rol;
        this.avatarUrl = avatarUrl;
    }

    public String getToken() { return token; }
    public String getTipo() { return tipo; }
    public Long getId() { return id; }
    public String getNombreCompleto() { return nombreCompleto; }
    public String getCorreo() { return correo; }
    public Role getRol() { return rol; }
    public String getAvatarUrl() { return avatarUrl; }
}

/**
 * F-02 – Pantalla Registro de Usuario: datos del formulario de registro.
 * Campos: nombre, documento, correo, teléfono, rol, contraseña.
 * Validación en tiempo real de campos obligatorios (la API valida con @Valid).
 */
class RegistroRequestDto {
    @NotBlank(message = "El nombre completo es obligatorio")
    @Size(min = 3, max = 120)
    private String nombreCompleto;

    @NotNull(message = "El tipo de documento es obligatorio")
    private TipoDocumento tipoDocumento;

    @NotBlank(message = "El número de documento es obligatorio")
    @Size(min = 5, max = 20)
    private String numeroDocumento;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Formato de correo inválido")
    private String correo;

    @NotBlank(message = "El teléfono es obligatorio")
    @Pattern(regexp = "^[0-9+\\-\\s]{7,15}$", message = "Formato de teléfono inválido")
    private String telefono;

    @NotNull(message = "El rol es obligatorio")
    private Role rol;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*[0-9]).{8,}$",
             message = "La contraseña debe tener al menos una mayúscula y un número")
    private String password;

    /** Opcional: solo aplica si rol == MEDICO. Especialidad médica para crear el PerfilMedico. */
    private com.sighosp.entity.Especialidad especialidad;

    // Getters & Setters
    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String v) { this.nombreCompleto = v; }
    public TipoDocumento getTipoDocumento() { return tipoDocumento; }
    public void setTipoDocumento(TipoDocumento v) { this.tipoDocumento = v; }
    public String getNumeroDocumento() { return numeroDocumento; }
    public void setNumeroDocumento(String v) { this.numeroDocumento = v; }
    public String getCorreo() { return correo; }
    public void setCorreo(String v) { this.correo = v; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String v) { this.telefono = v; }
    public Role getRol() { return rol; }
    public void setRol(Role v) { this.rol = v; }
    public String getPassword() { return password; }
    public void setPassword(String v) { this.password = v; }
    public com.sighosp.entity.Especialidad getEspecialidad() { return especialidad; }
    public void setEspecialidad(com.sighosp.entity.Especialidad v) { this.especialidad = v; }
}

/**
 * Respuesta genérica de mensaje para operaciones simples.
 */
class MensajeResponseDto {
    private String mensaje;
    private boolean exito;

    public MensajeResponseDto(String mensaje, boolean exito) {
        this.mensaje = mensaje;
        this.exito = exito;
    }

    public String getMensaje() { return mensaje; }
    public boolean isExito() { return exito; }
}

/**
 * Perfil del usuario autenticado (para el navbar y dashboards).
 * Sprint 1 – Navbar y Menú Lateral: avatar y nombre de usuario.
 */
class UsuarioPerfilDto {
    private Long id;
    private String nombreCompleto;
    private String correo;
    private String telefono;
    private Role rol;
    private String avatarUrl;
    private String fechaRegistro;

    public UsuarioPerfilDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String v) { this.nombreCompleto = v; }
    public String getCorreo() { return correo; }
    public void setCorreo(String v) { this.correo = v; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String v) { this.telefono = v; }
    public Role getRol() { return rol; }
    public void setRol(Role v) { this.rol = v; }
    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String v) { this.avatarUrl = v; }
    public String getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(String v) { this.fechaRegistro = v; }
}

// Clase pública del archivo (requerida por Java)
public class AuthDtos {
    public static class LoginRequest extends LoginRequestDto {}
    public static class LoginResponse extends LoginResponseDto {
        public LoginResponse() { super(); }
        public LoginResponse(String token, Long id, String nombre, String correo, Role rol, String avatar) {
            super(token, id, nombre, correo, rol, avatar);
        }
    }
    public static class RegistroRequest extends RegistroRequestDto {}
    public static class MensajeResponse extends MensajeResponseDto {
        public MensajeResponse(String msg, boolean ok) { super(msg, ok); }
    }
    public static class UsuarioPerfil extends UsuarioPerfilDto {}
}
