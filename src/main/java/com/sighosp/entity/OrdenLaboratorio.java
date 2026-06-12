package com.sighosp.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Orden de examen de laboratorio – Sprint 4 (F-27).
 */
@Entity
@Table(name = "ordenes_laboratorio")
public class OrdenLaboratorio {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "historia_clinica_id", nullable = false)
    private HistoriaClinica historiaClinica;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medico_id", nullable = false)
    private Usuario medico;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "paciente_id", nullable = false)
    private Usuario paciente;

    @Column(name = "codigo_orden", unique = true, length = 15)
    private String codigoOrden;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private EstadoOrden estado = EstadoOrden.PENDIENTE;

    @Column(length = 500)
    private String indicaciones;

    @Column(name = "fecha_solicitud", nullable = false)
    private LocalDateTime fechaSolicitud;

    @OneToMany(mappedBy = "orden", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ResultadoLaboratorio> resultados = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        this.fechaSolicitud = LocalDateTime.now();
        this.codigoOrden = "LAB" + java.util.UUID.randomUUID().toString().replace("-","").substring(0,6).toUpperCase();
    }

    public enum EstadoOrden { PENDIENTE, EN_PROCESO, COMPLETADA, CANCELADA }

    public Long getId() { return id; }
    public HistoriaClinica getHistoriaClinica() { return historiaClinica; }
    public void setHistoriaClinica(HistoriaClinica h) { this.historiaClinica = h; }
    public Usuario getMedico() { return medico; }
    public void setMedico(Usuario m) { this.medico = m; }
    public Usuario getPaciente() { return paciente; }
    public void setPaciente(Usuario p) { this.paciente = p; }
    public String getCodigoOrden() { return codigoOrden; }
    public EstadoOrden getEstado() { return estado; }
    public void setEstado(EstadoOrden e) { this.estado = e; }
    public String getIndicaciones() { return indicaciones; }
    public void setIndicaciones(String v) { this.indicaciones = v; }
    public LocalDateTime getFechaSolicitud() { return fechaSolicitud; }
    public List<ResultadoLaboratorio> getResultados() { return resultados; }
}
