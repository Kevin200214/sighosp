package com.sighosp.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Entidad Cita Médica – SIGHOSP Sprint 2.
 *
 * Cubre:
 * - F-09: Agendar cita con selección de fecha/hora
 * - F-10: Listado de citas del paciente
 * - F-11: Cancelar / Reagendar cita
 * - F-12: Agenda semanal del médico
 * - F-13: Detalle de cita con datos del paciente
 * - F-14: Notificación simulada de confirmación
 */
@Entity
@Table(name = "citas")
public class Cita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Paciente que agenda la cita */
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "paciente_id", nullable = false)
    private Usuario paciente;

    /** Médico asignado */
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medico_id", nullable = false)
    private Usuario medico;

    /** Fecha de la cita */
    @NotNull
    @Column(name = "fecha_cita", nullable = false)
    private LocalDate fechaCita;

    /** Hora de inicio */
    @NotNull
    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    /** Hora de fin (calculada según duración de la cita del médico) */
    @Column(name = "hora_fin")
    private LocalTime horaFin;

    /** Modalidad: PRESENCIAL o TELEMEDICINA */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private ModalidadCita modalidad = ModalidadCita.PRESENCIAL;

    /** Estado de la cita */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private EstadoCita estado = EstadoCita.PENDIENTE;

    /** Motivo de consulta ingresado por el paciente */
    @NotBlank
    @Size(min = 5, max = 500)
    @Column(name = "motivo_consulta", nullable = false, length = 500)
    private String motivoConsulta;

    /** Notas del médico (visibles solo para médico y admin) */
    @Column(name = "notas_medico", length = 1000)
    private String notasMedico;

    /** Motivo de cancelación (si aplica) */
    @Column(name = "motivo_cancelacion", length = 300)
    private String motivoCancelacion;

    /** Prioridad de la cita */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private PrioridadCita prioridad = PrioridadCita.NORMAL;

    /** Fecha y hora en que se registró la cita en el sistema */
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    /** Fecha y hora de la última actualización */
    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    /** Código único para identificar la cita (para confirmación) */
    @Column(name = "codigo_confirmacion", length = 12, unique = true)
    private String codigoConfirmacion;

    /** Indica si se envió notificación de confirmación (F-14) */
    @Column(name = "notificacion_enviada")
    private boolean notificacionEnviada = false;

    @PrePersist
    protected void onCreate() {
        this.fechaCreacion = LocalDateTime.now();
        this.fechaActualizacion = LocalDateTime.now();
        // Generar código de confirmación único usando UUID
        this.codigoConfirmacion = "SH" + java.util.UUID.randomUUID().toString().replace("-","").substring(0,8).toUpperCase();
    }

    @PreUpdate
    protected void onUpdate() {
        this.fechaActualizacion = LocalDateTime.now();
    }

    // ---- Enums internos ----

    public enum ModalidadCita { PRESENCIAL, TELEMEDICINA }

    public enum EstadoCita {
        PENDIENTE, CONFIRMADA, EN_ATENCION, COMPLETADA, CANCELADA, NO_ASISTIO
    }

    public enum PrioridadCita { NORMAL, URGENTE }

    // ---- Getters & Setters ----
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Usuario getPaciente() { return paciente; }
    public void setPaciente(Usuario paciente) { this.paciente = paciente; }
    public Usuario getMedico() { return medico; }
    public void setMedico(Usuario medico) { this.medico = medico; }
    public LocalDate getFechaCita() { return fechaCita; }
    public void setFechaCita(LocalDate fechaCita) { this.fechaCita = fechaCita; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }
    public LocalTime getHoraFin() { return horaFin; }
    public void setHoraFin(LocalTime horaFin) { this.horaFin = horaFin; }
    public ModalidadCita getModalidad() { return modalidad; }
    public void setModalidad(ModalidadCita modalidad) { this.modalidad = modalidad; }
    public EstadoCita getEstado() { return estado; }
    public void setEstado(EstadoCita estado) { this.estado = estado; }
    public String getMotivoConsulta() { return motivoConsulta; }
    public void setMotivoConsulta(String motivoConsulta) { this.motivoConsulta = motivoConsulta; }
    public String getNotasMedico() { return notasMedico; }
    public void setNotasMedico(String notasMedico) { this.notasMedico = notasMedico; }
    public String getMotivoCancelacion() { return motivoCancelacion; }
    public void setMotivoCancelacion(String motivoCancelacion) { this.motivoCancelacion = motivoCancelacion; }
    public PrioridadCita getPrioridad() { return prioridad; }
    public void setPrioridad(PrioridadCita prioridad) { this.prioridad = prioridad; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public String getCodigoConfirmacion() { return codigoConfirmacion; }
    public boolean isNotificacionEnviada() { return notificacionEnviada; }
    public void setNotificacionEnviada(boolean notificacionEnviada) { this.notificacionEnviada = notificacionEnviada; }
}
