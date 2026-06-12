package com.sighosp.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * Entidad Usuario – SIGHOSP ClinicalCare S.A.S.
 * Sin Lombok – getters, setters y constructor manual para máxima compatibilidad.
 */
@Entity
@Table(name = "usuarios",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = "correo"),
           @UniqueConstraint(columnNames = "numero_documento")
       })
public class Usuario implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, max = 120, message = "El nombre debe tener entre 3 y 120 caracteres")
    @Column(name = "nombre_completo", nullable = false, length = 120)
    private String nombreCompleto;

    @NotBlank(message = "El número de documento es obligatorio")
    @Size(min = 5, max = 20, message = "El documento debe tener entre 5 y 20 caracteres")
    @Column(name = "numero_documento", nullable = false, length = 20)
    private String numeroDocumento;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_documento", nullable = false, length = 10)
    private TipoDocumento tipoDocumento = TipoDocumento.CC;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no tiene un formato válido")
    @Column(nullable = false, length = 150)
    private String correo;

    @NotBlank(message = "El teléfono es obligatorio")
    @Pattern(regexp = "^[0-9+\\-\\s]{7,15}$", message = "Teléfono inválido")
    @Column(nullable = false, length = 20)
    private String telefono;

    @NotNull(message = "El rol es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private Role rol;

    @NotBlank(message = "La contraseña es obligatoria")
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    @Column(name = "ultimo_login")
    private LocalDateTime ultimoLogin;

    @Column(nullable = false)
    private boolean activo = true;

    @Column(name = "avatar_url", length = 255)
    private String avatarUrl;

    // Constructor vacío requerido por JPA
    public Usuario() {}

    // --- Builder (sin Lombok) ---

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String nombreCompleto;
        private TipoDocumento tipoDocumento = TipoDocumento.CC;
        private String numeroDocumento;
        private String correo;
        private String telefono;
        private Role rol;
        private String passwordHash;
        private boolean activo = true;
        private String avatarUrl;

        public Builder nombreCompleto(String v)       { this.nombreCompleto  = v; return this; }
        public Builder tipoDocumento(TipoDocumento v) { this.tipoDocumento   = v; return this; }
        public Builder numeroDocumento(String v)      { this.numeroDocumento = v; return this; }
        public Builder correo(String v)               { this.correo          = v; return this; }
        public Builder telefono(String v)             { this.telefono        = v; return this; }
        public Builder rol(Role v)                    { this.rol             = v; return this; }
        public Builder passwordHash(String v)         { this.passwordHash    = v; return this; }
        public Builder activo(boolean v)              { this.activo          = v; return this; }
        public Builder avatarUrl(String v)            { this.avatarUrl       = v; return this; }

        public Usuario build() {
            Usuario u = new Usuario();
            u.nombreCompleto  = this.nombreCompleto;
            u.tipoDocumento   = this.tipoDocumento;
            u.numeroDocumento = this.numeroDocumento;
            u.correo          = this.correo;
            u.telefono        = this.telefono;
            u.rol             = this.rol;
            u.passwordHash    = this.passwordHash;
            u.activo          = this.activo;
            u.avatarUrl       = this.avatarUrl;
            return u;
        }
    }

    // --- Lifecycle ---

    @PrePersist
    protected void onCreate() {
        this.fechaRegistro = LocalDateTime.now();
    }

    // --- UserDetails (Spring Security) ---

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + this.rol.name()));
    }

    @Override
    public String getPassword() { return this.passwordHash; }

    @Override
    public String getUsername() { return this.correo; }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return this.activo; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return this.activo; }

    // --- Getters y Setters ---

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public String getNumeroDocumento() { return numeroDocumento; }
    public void setNumeroDocumento(String numeroDocumento) { this.numeroDocumento = numeroDocumento; }

    public TipoDocumento getTipoDocumento() { return tipoDocumento; }
    public void setTipoDocumento(TipoDocumento tipoDocumento) { this.tipoDocumento = tipoDocumento; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public Role getRol() { return rol; }
    public void setRol(Role rol) { this.rol = rol; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public LocalDateTime getUltimoLogin() { return ultimoLogin; }
    public void setUltimoLogin(LocalDateTime ultimoLogin) { this.ultimoLogin = ultimoLogin; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
}
