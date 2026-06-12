package com.sighosp.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Historia Clínica Electrónica – SIGHOSP Sprint 3.
 *
 * Cada registro representa un episodio de atención (una consulta).
 * F-16: Abrir HCE del paciente
 * F-17: Registrar nueva consulta
 * F-18: Diagnóstico CIE-10
 */
@Entity
@Table(name = "historia_clinica")
public class HistoriaClinica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ---- Participantes ----
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "paciente_id", nullable = false)
    private Usuario paciente;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medico_id", nullable = false)
    private Usuario medico;

    /** Cita asociada (opcional – puede crearse sin cita previa en urgencias) */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cita_id")
    private Cita cita;

    // ---- Campos clínicos (F-17) ----
    @NotBlank
    @Size(max = 500)
    @Column(name = "motivo_consulta", nullable = false, length = 500)
    private String motivoConsulta;

    @Size(max = 2000)
    @Column(length = 2000)
    private String anamnesis;

    @Size(max = 2000)
    @Column(name = "examen_fisico", length = 2000)
    private String examenFisico;

    @Size(max = 2000)
    @Column(name = "plan_tratamiento", length = 2000)
    private String planTratamiento;

    @Size(max = 1000)
    @Column(length = 1000)
    private String observaciones;

    // ---- Diagnóstico CIE-10 (F-18) ----
    @Column(name = "cie10_codigo", length = 10)
    private String cie10Codigo;

    @Column(name = "cie10_descripcion", length = 300)
    private String cie10Descripcion;

    @Column(name = "tipo_diagnostico", length = 20)
    private String tipoDiagnostico = "PRINCIPAL"; // PRINCIPAL, SECUNDARIO, COMPLICACION

    // ---- Estado del episodio ----
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private EstadoEpisodio estado = EstadoEpisodio.EN_CURSO;

    // ---- Signos vitales (F-19) ----
    @OneToMany(mappedBy = "historiaClinica", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<SignosVitales> signosVitales = new ArrayList<>();

    // ---- Prescripciones (F-20) ----
    @OneToMany(mappedBy = "historiaClinica", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Prescripcion> prescripciones = new ArrayList<>();

    // ---- Auditoría ----
    @Column(name = "fecha_consulta", nullable = false, updatable = false)
    private LocalDateTime fechaConsulta;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @PrePersist
    protected void onCreate() {
        this.fechaConsulta = LocalDateTime.now();
        this.fechaActualizacion = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.fechaActualizacion = LocalDateTime.now();
    }

    public enum EstadoEpisodio { EN_CURSO, CERRADO, ANULADO }

    // ---- Getters & Setters ----
    public Long getId() { return id; }
    public Usuario getPaciente() { return paciente; }
    public void setPaciente(Usuario p) { this.paciente = p; }
    public Usuario getMedico() { return medico; }
    public void setMedico(Usuario m) { this.medico = m; }
    public Cita getCita() { return cita; }
    public void setCita(Cita c) { this.cita = c; }
    public String getMotivoConsulta() { return motivoConsulta; }
    public void setMotivoConsulta(String v) { this.motivoConsulta = v; }
    public String getAnamnesis() { return anamnesis; }
    public void setAnamnesis(String v) { this.anamnesis = v; }
    public String getExamenFisico() { return examenFisico; }
    public void setExamenFisico(String v) { this.examenFisico = v; }
    public String getPlanTratamiento() { return planTratamiento; }
    public void setPlanTratamiento(String v) { this.planTratamiento = v; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String v) { this.observaciones = v; }
    public String getCie10Codigo() { return cie10Codigo; }
    public void setCie10Codigo(String v) { this.cie10Codigo = v; }
    public String getCie10Descripcion() { return cie10Descripcion; }
    public void setCie10Descripcion(String v) { this.cie10Descripcion = v; }
    public String getTipoDiagnostico() { return tipoDiagnostico; }
    public void setTipoDiagnostico(String v) { this.tipoDiagnostico = v; }
    public EstadoEpisodio getEstado() { return estado; }
    public void setEstado(EstadoEpisodio v) { this.estado = v; }
    public List<SignosVitales> getSignosVitales() { return signosVitales; }
    public List<Prescripcion> getPrescripciones() { return prescripciones; }
    public LocalDateTime getFechaConsulta() { return fechaConsulta; }
    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
}
