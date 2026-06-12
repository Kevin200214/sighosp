package com.sighosp.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Prescripción Médica Digital – SIGHOSP Sprint 3.
 * F-20: Emitir prescripción con medicamentos, dosis y duración.
 * F-21: Vista formateada descargable como PDF.
 */
@Entity
@Table(name = "prescripciones")
public class Prescripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "historia_clinica_id", nullable = false)
    private HistoriaClinica historiaClinica;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medico_id", nullable = false)
    private Usuario medico;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "paciente_id", nullable = false)
    private Usuario paciente;

    /** Diagnóstico de referencia */
    @Column(name = "diagnostico_referencia", length = 300)
    private String diagnosticoReferencia;

    /** Código único para dispensación en farmacia */
    @Column(name = "codigo_prescripcion", unique = true, length = 15)
    private String codigoPrescripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private EstadoPrescripcion estado = EstadoPrescripcion.ACTIVA;

    @Column(name = "observaciones_generales", length = 500)
    private String observacionesGenerales;

    /** Líneas de medicamentos */
    @OneToMany(mappedBy = "prescripcion", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
    private List<LineaMedicamento> medicamentos = new ArrayList<>();

    @Column(name = "fecha_emision", nullable = false, updatable = false)
    private LocalDateTime fechaEmision;

    @PrePersist
    protected void onCreate() {
        this.fechaEmision = LocalDateTime.now();
        this.codigoPrescripcion = "RX" + java.util.UUID.randomUUID().toString().replace("-","").substring(0,8).toUpperCase();
    }

    public enum EstadoPrescripcion { ACTIVA, DISPENSADA, VENCIDA, ANULADA }

    // ---- Getters & Setters ----
    public Long getId() { return id; }
    public HistoriaClinica getHistoriaClinica() { return historiaClinica; }
    public void setHistoriaClinica(HistoriaClinica h) { this.historiaClinica = h; }
    public Usuario getMedico() { return medico; }
    public void setMedico(Usuario m) { this.medico = m; }
    public Usuario getPaciente() { return paciente; }
    public void setPaciente(Usuario p) { this.paciente = p; }
    public String getDiagnosticoReferencia() { return diagnosticoReferencia; }
    public void setDiagnosticoReferencia(String v) { this.diagnosticoReferencia = v; }
    public String getCodigoPrescripcion() { return codigoPrescripcion; }
    public EstadoPrescripcion getEstado() { return estado; }
    public void setEstado(EstadoPrescripcion v) { this.estado = v; }
    public String getObservacionesGenerales() { return observacionesGenerales; }
    public void setObservacionesGenerales(String v) { this.observacionesGenerales = v; }
    public List<LineaMedicamento> getMedicamentos() { return medicamentos; }
    public void setMedicamentos(List<LineaMedicamento> m) { this.medicamentos = m; }
    public LocalDateTime getFechaEmision() { return fechaEmision; }
}
