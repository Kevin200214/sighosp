package com.sighosp.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Inventario de medicamentos en farmacia – Sprint 4 (F-29).
 */
@Entity
@Table(name = "medicamentos_inventario")
public class MedicamentoInventario {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "nombre_medicamento", nullable = false, length = 200)
    private String nombreMedicamento;

    /** Código ATC del medicamento */
    @Column(name = "codigo_atc", length = 20)
    private String codigoAtc;

    @Column(name = "forma_farmaceutica", length = 50)
    private String formaFarmaceutica;

    @Column(length = 50)
    private String concentracion;

    @NotNull
    @Column(name = "stock_disponible", nullable = false)
    private Integer stockDisponible = 0;

    @Column(name = "stock_minimo")
    private Integer stockMinimo = 10;

    @Column(name = "fecha_vencimiento")
    private LocalDate fechaVencimiento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private EstadoMedicamento estado = EstadoMedicamento.DISPONIBLE;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @PrePersist @PreUpdate
    protected void onSave() { this.fechaActualizacion = LocalDateTime.now(); }

    public enum EstadoMedicamento { DISPONIBLE, AGOTADO, POR_VENCER, VENCIDO }

    public Long getId() { return id; }
    public String getNombreMedicamento() { return nombreMedicamento; }
    public void setNombreMedicamento(String v) { this.nombreMedicamento = v; }
    public String getCodigoAtc() { return codigoAtc; }
    public void setCodigoAtc(String v) { this.codigoAtc = v; }
    public String getFormaFarmaceutica() { return formaFarmaceutica; }
    public void setFormaFarmaceutica(String v) { this.formaFarmaceutica = v; }
    public String getConcentracion() { return concentracion; }
    public void setConcentracion(String v) { this.concentracion = v; }
    public Integer getStockDisponible() { return stockDisponible; }
    public void setStockDisponible(Integer v) { this.stockDisponible = v; }
    public Integer getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(Integer v) { this.stockMinimo = v; }
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDate v) { this.fechaVencimiento = v; }
    public EstadoMedicamento getEstado() { return estado; }
    public void setEstado(EstadoMedicamento v) { this.estado = v; }
    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
}
