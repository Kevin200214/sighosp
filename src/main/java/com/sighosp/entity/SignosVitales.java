package com.sighosp.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Signos Vitales – SIGHOSP Sprint 3.
 * F-19: Registro con semáforo de estado (normal / alerta / crítico).
 */
@Entity
@Table(name = "signos_vitales")
public class SignosVitales {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "historia_clinica_id", nullable = false)
    private HistoriaClinica historiaClinica;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registrado_por_id")
    private Usuario registradoPor;

    // ---- Parámetros vitales ----
    /** Temperatura en °C */
    @Column(name = "temperatura")
    private Double temperatura;

    /** Presión sistólica en mmHg */
    @Column(name = "presion_sistolica")
    private Integer presionSistolica;

    /** Presión diastólica en mmHg */
    @Column(name = "presion_diastolica")
    private Integer presionDiastolica;

    /** Frecuencia cardíaca en lpm */
    @Column(name = "frecuencia_cardiaca")
    private Integer frecuenciaCardiaca;

    /** Saturación de oxígeno SpO2 en % */
    @Column(name = "saturacion_oxigeno")
    private Integer saturacionOxigeno;

    /** Frecuencia respiratoria en rpm */
    @Column(name = "frecuencia_respiratoria")
    private Integer frecuenciaRespiratoria;

    /** Peso en kg */
    @Column(name = "peso_kg")
    private Double pesoKg;

    /** Talla en cm */
    @Column(name = "talla_cm")
    private Double tallaCm;

    /** Glucemia capilar en mg/dL */
    @Column(name = "glucemia")
    private Integer glucemia;

    /** Estado calculado automáticamente */
    @Enumerated(EnumType.STRING)
    @Column(name = "estado_general", length = 10)
    private EstadoSignos estadoGeneral = EstadoSignos.NORMAL;

    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    @PrePersist
    protected void onCreate() {
        this.fechaRegistro = LocalDateTime.now();
        calcularEstado();
    }

    public enum EstadoSignos { NORMAL, ALERTA, CRITICO }

    /**
     * Calcula el semáforo de estado según rangos clínicos estándar.
     * F-19: Semáforo de estado (normal/alerta/crítico)
     */
    public void calcularEstado() {
        boolean critico = false;
        boolean alerta  = false;

        if (temperatura != null) {
            if (temperatura < 35.0 || temperatura > 40.0) critico = true;
            else if (temperatura < 36.0 || temperatura > 37.5) alerta = true;
        }
        if (presionSistolica != null) {
            if (presionSistolica < 80 || presionSistolica > 180) critico = true;
            else if (presionSistolica < 90 || presionSistolica > 140) alerta = true;
        }
        if (presionDiastolica != null) {
            if (presionDiastolica < 50 || presionDiastolica > 120) critico = true;
            else if (presionDiastolica < 60 || presionDiastolica > 90) alerta = true;
        }
        if (frecuenciaCardiaca != null) {
            if (frecuenciaCardiaca < 40 || frecuenciaCardiaca > 150) critico = true;
            else if (frecuenciaCardiaca < 60 || frecuenciaCardiaca > 100) alerta = true;
        }
        if (saturacionOxigeno != null) {
            if (saturacionOxigeno < 90) critico = true;
            else if (saturacionOxigeno < 95) alerta = true;
        }
        if (glucemia != null) {
            if (glucemia < 50 || glucemia > 400) critico = true;
            else if (glucemia < 70 || glucemia > 180) alerta = true;
        }

        this.estadoGeneral = critico ? EstadoSignos.CRITICO
                           : alerta  ? EstadoSignos.ALERTA
                           : EstadoSignos.NORMAL;
    }

    // ---- Getters & Setters ----
    public Long getId() { return id; }
    public HistoriaClinica getHistoriaClinica() { return historiaClinica; }
    public void setHistoriaClinica(HistoriaClinica h) { this.historiaClinica = h; }
    public Usuario getRegistradoPor() { return registradoPor; }
    public void setRegistradoPor(Usuario u) { this.registradoPor = u; }
    public Double getTemperatura() { return temperatura; }
    public void setTemperatura(Double v) { this.temperatura = v; }
    public Integer getPresionSistolica() { return presionSistolica; }
    public void setPresionSistolica(Integer v) { this.presionSistolica = v; }
    public Integer getPresionDiastolica() { return presionDiastolica; }
    public void setPresionDiastolica(Integer v) { this.presionDiastolica = v; }
    public Integer getFrecuenciaCardiaca() { return frecuenciaCardiaca; }
    public void setFrecuenciaCardiaca(Integer v) { this.frecuenciaCardiaca = v; }
    public Integer getSaturacionOxigeno() { return saturacionOxigeno; }
    public void setSaturacionOxigeno(Integer v) { this.saturacionOxigeno = v; }
    public Integer getFrecuenciaRespiratoria() { return frecuenciaRespiratoria; }
    public void setFrecuenciaRespiratoria(Integer v) { this.frecuenciaRespiratoria = v; }
    public Double getPesoKg() { return pesoKg; }
    public void setPesoKg(Double v) { this.pesoKg = v; }
    public Double getTallaCm() { return tallaCm; }
    public void setTallaCm(Double v) { this.tallaCm = v; }
    public Integer getGlucemia() { return glucemia; }
    public void setGlucemia(Integer v) { this.glucemia = v; }
    public EstadoSignos getEstadoGeneral() { return estadoGeneral; }
    public void setEstadoGeneral(EstadoSignos v) { this.estadoGeneral = v; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
}
