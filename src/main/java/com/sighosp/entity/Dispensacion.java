package com.sighosp.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * Registro de dispensación de medicamentos – Sprint 4 (F-30).
 */
@Entity
@Table(name = "dispensaciones")
public class Dispensacion {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prescripcion_id", nullable = false)
    private Prescripcion prescripcion;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medicamento_id", nullable = false)
    private MedicamentoInventario medicamento;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "farmaceutico_id", nullable = false)
    private Usuario farmaceutico;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "paciente_id", nullable = false)
    private Usuario paciente;

    @NotNull
    @Column(nullable = false)
    private Integer cantidadDispensada;

    @Column(length = 300)
    private String observaciones;

    @Column(name = "fecha_dispensacion", nullable = false)
    private LocalDateTime fechaDispensacion;

    @PrePersist
    protected void onCreate() { this.fechaDispensacion = LocalDateTime.now(); }

    public Long getId() { return id; }
    public Prescripcion getPrescripcion() { return prescripcion; }
    public void setPrescripcion(Prescripcion p) { this.prescripcion = p; }
    public MedicamentoInventario getMedicamento() { return medicamento; }
    public void setMedicamento(MedicamentoInventario m) { this.medicamento = m; }
    public Usuario getFarmaceutico() { return farmaceutico; }
    public void setFarmaceutico(Usuario u) { this.farmaceutico = u; }
    public Usuario getPaciente() { return paciente; }
    public void setPaciente(Usuario u) { this.paciente = u; }
    public Integer getCantidadDispensada() { return cantidadDispensada; }
    public void setCantidadDispensada(Integer v) { this.cantidadDispensada = v; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String v) { this.observaciones = v; }
    public LocalDateTime getFechaDispensacion() { return fechaDispensacion; }
}
