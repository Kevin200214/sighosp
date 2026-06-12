package com.sighosp.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

/**
 * Línea de medicamento dentro de una prescripción.
 * Sprint 3 – F-20
 */
@Entity
@Table(name = "lineas_medicamento")
public class LineaMedicamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prescripcion_id", nullable = false)
    private Prescripcion prescripcion;

    @NotBlank
    @Column(name = "nombre_medicamento", nullable = false, length = 200)
    private String nombreMedicamento;

    /** Concentración: "500mg", "10mg/ml" */
    @Column(length = 50)
    private String concentracion;

    /** Forma farmacéutica: Tableta, Cápsula, Jarabe, Inyectable */
    @Column(name = "forma_farmaceutica", length = 50)
    private String formaFarmaceutica;

    /** Dosis por toma: "1 tableta", "5ml" */
    @Column(nullable = false, length = 100)
    private String dosis;

    /** Vía de administración */
    @Column(name = "via_administracion", length = 50)
    private String viaAdministracion = "Oral";

    /** Frecuencia: "Cada 8 horas", "Dos veces al día" */
    @Column(nullable = false, length = 100)
    private String frecuencia;

    /** Duración: "7 días", "30 días", "Indefinido" */
    @Column(nullable = false, length = 50)
    private String duracion;

    /** Indicaciones especiales: "Tomar con alimentos", "Evitar alcohol" */
    @Column(name = "indicaciones_especiales", length = 300)
    private String indicacionesEspeciales;

    @Column(name = "cantidad_dispensar")
    private Integer cantidadDispensar;

    // ---- Getters & Setters ----
    public Long getId() { return id; }
    public Prescripcion getPrescripcion() { return prescripcion; }
    public void setPrescripcion(Prescripcion p) { this.prescripcion = p; }
    public String getNombreMedicamento() { return nombreMedicamento; }
    public void setNombreMedicamento(String v) { this.nombreMedicamento = v; }
    public String getConcentracion() { return concentracion; }
    public void setConcentracion(String v) { this.concentracion = v; }
    public String getFormaFarmaceutica() { return formaFarmaceutica; }
    public void setFormaFarmaceutica(String v) { this.formaFarmaceutica = v; }
    public String getDosis() { return dosis; }
    public void setDosis(String v) { this.dosis = v; }
    public String getViaAdministracion() { return viaAdministracion; }
    public void setViaAdministracion(String v) { this.viaAdministracion = v; }
    public String getFrecuencia() { return frecuencia; }
    public void setFrecuencia(String v) { this.frecuencia = v; }
    public String getDuracion() { return duracion; }
    public void setDuracion(String v) { this.duracion = v; }
    public String getIndicacionesEspeciales() { return indicacionesEspeciales; }
    public void setIndicacionesEspeciales(String v) { this.indicacionesEspeciales = v; }
    public Integer getCantidadDispensar() { return cantidadDispensar; }
    public void setCantidadDispensar(Integer v) { this.cantidadDispensar = v; }
}
