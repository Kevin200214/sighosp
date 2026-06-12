package com.sighosp.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

/**
 * Resultado de un examen de laboratorio – Sprint 4 (F-28).
 */
@Entity
@Table(name = "resultados_laboratorio")
public class ResultadoLaboratorio {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "orden_id", nullable = false)
    private OrdenLaboratorio orden;

    /** Código LOINC del examen (F-27) */
    @NotBlank
    @Column(name = "loinc_codigo", nullable = false, length = 20)
    private String loincCodigo;

    @NotBlank
    @Column(name = "nombre_examen", nullable = false, length = 200)
    private String nombreExamen;

    @Column(name = "valor_resultado", length = 100)
    private String valorResultado;

    @Column(name = "unidad_medida", length = 50)
    private String unidadMedida;

    @Column(name = "rango_referencia", length = 100)
    private String rangoReferencia;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private EstadoResultado estadoResultado = EstadoResultado.PENDIENTE;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registrado_por_id")
    private Usuario registradoPor;

    @Column(name = "observaciones", length = 500)
    private String observaciones;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;

    @PrePersist @PreUpdate
    protected void onSave() { this.fechaRegistro = LocalDateTime.now(); }

    public enum EstadoResultado { PENDIENTE, NORMAL, ANORMAL, CRITICO }

    public Long getId() { return id; }
    public OrdenLaboratorio getOrden() { return orden; }
    public void setOrden(OrdenLaboratorio o) { this.orden = o; }
    public String getLoincCodigo() { return loincCodigo; }
    public void setLoincCodigo(String v) { this.loincCodigo = v; }
    public String getNombreExamen() { return nombreExamen; }
    public void setNombreExamen(String v) { this.nombreExamen = v; }
    public String getValorResultado() { return valorResultado; }
    public void setValorResultado(String v) { this.valorResultado = v; }
    public String getUnidadMedida() { return unidadMedida; }
    public void setUnidadMedida(String v) { this.unidadMedida = v; }
    public String getRangoReferencia() { return rangoReferencia; }
    public void setRangoReferencia(String v) { this.rangoReferencia = v; }
    public EstadoResultado getEstadoResultado() { return estadoResultado; }
    public void setEstadoResultado(EstadoResultado v) { this.estadoResultado = v; }
    public Usuario getRegistradoPor() { return registradoPor; }
    public void setRegistradoPor(Usuario u) { this.registradoPor = u; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String v) { this.observaciones = v; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
}
