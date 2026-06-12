package com.sighosp.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

/**
 * Línea de detalle de una factura – SIGHOSP Sprint 5.
 * Representa un servicio, medicamento o examen incluido en la factura.
 */
@Entity
@Table(name = "lineas_factura")
public class LineaFactura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "factura_id", nullable = false)
    private Factura factura;

    /** Tipo: CONSULTA, MEDICAMENTO, LABORATORIO, PROCEDIMIENTO */
    @Column(name = "tipo_servicio", nullable = false, length = 20)
    private String tipoServicio;

    @NotBlank
    @Column(name = "descripcion", nullable = false, length = 300)
    private String descripcion;

    @Column(name = "cantidad")
    private int cantidad = 1;

    @Column(name = "valor_unitario", precision = 12, scale = 2)
    private BigDecimal valorUnitario = BigDecimal.ZERO;

    @Column(name = "valor_total", precision = 12, scale = 2)
    private BigDecimal valorTotal = BigDecimal.ZERO;

    // ---- Getters & Setters ----
    public Long getId() { return id; }
    public Factura getFactura() { return factura; }
    public void setFactura(Factura f) { this.factura = f; }
    public String getTipoServicio() { return tipoServicio; }
    public void setTipoServicio(String v) { this.tipoServicio = v; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String v) { this.descripcion = v; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int v) { this.cantidad = v; }
    public BigDecimal getValorUnitario() { return valorUnitario; }
    public void setValorUnitario(BigDecimal v) { this.valorUnitario = v; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public void setValorTotal(BigDecimal v) { this.valorTotal = v; }
}
