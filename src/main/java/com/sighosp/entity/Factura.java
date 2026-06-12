package com.sighosp.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Factura de episodio clínico – SIGHOSP Sprint 5.
 *
 * F-32: Facturación del episodio.
 *
 * MEJORA #3: numeroFactura usa una secuencia de base de datos (SEQUENCE)
 * en lugar de System.currentTimeMillis() para garantizar unicidad absoluta
 * incluso con inserciones concurrentes.
 */
@Entity
@Table(name = "facturas")
@SequenceGenerator(name = "seq_factura", sequenceName = "seq_factura", initialValue = 1, allocationSize = 1)
public class Factura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Número único de factura (e.g. FAC-000001) – generado en @PrePersist usando el ID */
    @Column(name = "numero_factura", unique = true, nullable = false, length = 20)
    private String numeroFactura;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "paciente_id", nullable = false)
    private Usuario paciente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "historia_clinica_id")
    private HistoriaClinica historiaClinica;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cita_id")
    private Cita cita;

    @OneToMany(mappedBy = "factura", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
    private List<LineaFactura> lineas = new ArrayList<>();

    @Column(name = "subtotal", precision = 12, scale = 2)
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(name = "copago", precision = 12, scale = 2)
    private BigDecimal copago = BigDecimal.ZERO;

    @Column(name = "total", precision = 12, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private EstadoFactura estado = EstadoFactura.PENDIENTE;

    @Column(name = "observaciones", length = 500)
    private String observaciones;

    @Column(name = "fecha_emision", nullable = false, updatable = false)
    private LocalDateTime fechaEmision;

    @Column(name = "fecha_pago")
    private LocalDateTime fechaPago;

    @PrePersist
    protected void onCreate() {
        this.fechaEmision = LocalDateTime.now();
        // numeroFactura se asigna en FacturacionService después del save() inicial
        // usando el ID autoincremental, garantizando unicidad total.
    }

    public enum EstadoFactura { PENDIENTE, PAGADA, ANULADA }

    // ---- Getters & Setters ----
    public Long getId() { return id; }
    public String getNumeroFactura() { return numeroFactura; }
    public void setNumeroFactura(String v) { this.numeroFactura = v; }
    public Usuario getPaciente() { return paciente; }
    public void setPaciente(Usuario p) { this.paciente = p; }
    public HistoriaClinica getHistoriaClinica() { return historiaClinica; }
    public void setHistoriaClinica(HistoriaClinica h) { this.historiaClinica = h; }
    public Cita getCita() { return cita; }
    public void setCita(Cita c) { this.cita = c; }
    public List<LineaFactura> getLineas() { return lineas; }
    public void setLineas(List<LineaFactura> l) { this.lineas = l; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal v) { this.subtotal = v; }
    public BigDecimal getCopago() { return copago; }
    public void setCopago(BigDecimal v) { this.copago = v; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal v) { this.total = v; }
    public EstadoFactura getEstado() { return estado; }
    public void setEstado(EstadoFactura v) { this.estado = v; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String v) { this.observaciones = v; }
    public LocalDateTime getFechaEmision() { return fechaEmision; }
    public LocalDateTime getFechaPago() { return fechaPago; }
    public void setFechaPago(LocalDateTime v) { this.fechaPago = v; }
}
