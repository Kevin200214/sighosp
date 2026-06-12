package com.sighosp.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Perfil profesional del médico en SIGHOSP.
 * Sprint 2 – F-08, F-12, F-15
 *
 * Extiende la información del Usuario con datos clínicos del médico.
 */
@Entity
@Table(name = "perfiles_medico")
public class PerfilMedico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Relación 1:1 con Usuario */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;

    /** Especialidad principal del médico */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private Especialidad especialidad;

    /** Registro médico profesional */
    @Column(name = "registro_medico", length = 30)
    private String registroMedico;

    /** Descripción breve o perfil profesional */
    @Column(length = 500)
    private String descripcion;

    /** Duración por defecto de cada cita en minutos */
    @Column(name = "duracion_cita_min", nullable = false)
    private int duracionCitaMin = 30;

    /** Aceptar citas de telemedicina */
    @Column(name = "acepta_telemedicina", nullable = false)
    private boolean aceptaTelemedicina = true;

    @Column(name = "fecha_registro", updatable = false)
    private LocalDateTime fechaRegistro;

    @PrePersist
    protected void onCreate() { this.fechaRegistro = LocalDateTime.now(); }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public Especialidad getEspecialidad() { return especialidad; }
    public void setEspecialidad(Especialidad especialidad) { this.especialidad = especialidad; }
    public String getRegistroMedico() { return registroMedico; }
    public void setRegistroMedico(String registroMedico) { this.registroMedico = registroMedico; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public int getDuracionCitaMin() { return duracionCitaMin; }
    public void setDuracionCitaMin(int duracionCitaMin) { this.duracionCitaMin = duracionCitaMin; }
    public boolean isAceptaTelemedicina() { return aceptaTelemedicina; }
    public void setAceptaTelemedicina(boolean aceptaTelemedicina) { this.aceptaTelemedicina = aceptaTelemedicina; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
}
