package com.sighosp.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTOs de Facturación – SIGHOSP Sprint 5.
 *
 * F-32: Facturación del episodio
 * F-33: Dashboard de administrador (KPIs + ingresos)
 * F-34: Tablero de turno de enfermería
 * F-35: Reportes exportables
 */
public class FacturaDtos {

    // =====================
    // F-32 – Factura
    // =====================

    public static class LineaFacturaDto {
        private String tipoServicio;
        private String descripcion;
        private int cantidad;
        private BigDecimal valorUnitario;
        private BigDecimal valorTotal;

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

    public static class FacturaDto {
        private Long id;
        private String numeroFactura;
        private String nombrePaciente;
        private String fechaEmision;
        private List<LineaFacturaDto> lineas;
        private BigDecimal subtotal;
        private BigDecimal copago;
        private BigDecimal total;
        private String estado;

        public Long getId() { return id; }
        public void setId(Long v) { this.id = v; }
        public String getNumeroFactura() { return numeroFactura; }
        public void setNumeroFactura(String v) { this.numeroFactura = v; }
        public String getNombrePaciente() { return nombrePaciente; }
        public void setNombrePaciente(String v) { this.nombrePaciente = v; }
        public String getFechaEmision() { return fechaEmision; }
        public void setFechaEmision(String v) { this.fechaEmision = v; }
        public List<LineaFacturaDto> getLineas() { return lineas; }
        public void setLineas(List<LineaFacturaDto> v) { this.lineas = v; }
        public BigDecimal getSubtotal() { return subtotal; }
        public void setSubtotal(BigDecimal v) { this.subtotal = v; }
        public BigDecimal getCopago() { return copago; }
        public void setCopago(BigDecimal v) { this.copago = v; }
        public BigDecimal getTotal() { return total; }
        public void setTotal(BigDecimal v) { this.total = v; }
        public String getEstado() { return estado; }
        public void setEstado(String v) { this.estado = v; }
    }

    public static class GenerarFacturaRequest {
        private Long historiaClinicaId;
        private Long citaId;
        private BigDecimal copago;
        private String observaciones;

        public Long getHistoriaClinicaId() { return historiaClinicaId; }
        public void setHistoriaClinicaId(Long v) { this.historiaClinicaId = v; }
        public Long getCitaId() { return citaId; }
        public void setCitaId(Long v) { this.citaId = v; }
        public BigDecimal getCopago() { return copago; }
        public void setCopago(BigDecimal v) { this.copago = v; }
        public String getObservaciones() { return observaciones; }
        public void setObservaciones(String v) { this.observaciones = v; }
    }

    // =====================
    // F-33 – Dashboard Admin KPIs
    // =====================

    public static class KpiAdminDto {
        private long totalPacientes;
        private long citasHoy;
        private long medicosActivos;
        private long citasCanceladasMes;
        private BigDecimal ingresosMes;
        private long facturasEmitidasMes;
        private List<CitaEspecialidadDto> citasPorEspecialidad;
        private List<IngresosMesDto> ingresosPorMes;

        public long getTotalPacientes() { return totalPacientes; }
        public void setTotalPacientes(long v) { this.totalPacientes = v; }
        public long getCitasHoy() { return citasHoy; }
        public void setCitasHoy(long v) { this.citasHoy = v; }
        public long getMedicosActivos() { return medicosActivos; }
        public void setMedicosActivos(long v) { this.medicosActivos = v; }
        public long getCitasCanceladasMes() { return citasCanceladasMes; }
        public void setCitasCanceladasMes(long v) { this.citasCanceladasMes = v; }
        public BigDecimal getIngresosMes() { return ingresosMes; }
        public void setIngresosMes(BigDecimal v) { this.ingresosMes = v; }
        public long getFacturasEmitidasMes() { return facturasEmitidasMes; }
        public void setFacturasEmitidasMes(long v) { this.facturasEmitidasMes = v; }
        public List<CitaEspecialidadDto> getCitasPorEspecialidad() { return citasPorEspecialidad; }
        public void setCitasPorEspecialidad(List<CitaEspecialidadDto> v) { this.citasPorEspecialidad = v; }
        public List<IngresosMesDto> getIngresosPorMes() { return ingresosPorMes; }
        public void setIngresosPorMes(List<IngresosMesDto> v) { this.ingresosPorMes = v; }
    }

    public static class CitaEspecialidadDto {
        private String especialidad;
        private long cantidad;
        private String color;

        public String getEspecialidad() { return especialidad; }
        public void setEspecialidad(String v) { this.especialidad = v; }
        public long getCantidad() { return cantidad; }
        public void setCantidad(long v) { this.cantidad = v; }
        public String getColor() { return color; }
        public void setColor(String v) { this.color = v; }
    }

    public static class IngresosMesDto {
        private String mes;
        private BigDecimal total;

        public String getMes() { return mes; }
        public void setMes(String v) { this.mes = v; }
        public BigDecimal getTotal() { return total; }
        public void setTotal(BigDecimal v) { this.total = v; }
    }

    // =====================
    // F-34 – Tablero Enfermería
    // =====================

    public static class PacienteTurnoDto {
        private Long id;
        private String nombre;
        private String servicio;
        private String cama;
        private String estadoSalud; // ESTABLE, ALERTA, CRITICO
        private String diagnosticoPrincipal;
        private boolean medicacionPendiente;
        private String proximaMedicacion;
        private String notasEnfermeria;

        public Long getId() { return id; }
        public void setId(Long v) { this.id = v; }
        public String getNombre() { return nombre; }
        public void setNombre(String v) { this.nombre = v; }
        public String getServicio() { return servicio; }
        public void setServicio(String v) { this.servicio = v; }
        public String getCama() { return cama; }
        public void setCama(String v) { this.cama = v; }
        public String getEstadoSalud() { return estadoSalud; }
        public void setEstadoSalud(String v) { this.estadoSalud = v; }
        public String getDiagnosticoPrincipal() { return diagnosticoPrincipal; }
        public void setDiagnosticoPrincipal(String v) { this.diagnosticoPrincipal = v; }
        public boolean isMedicacionPendiente() { return medicacionPendiente; }
        public void setMedicacionPendiente(boolean v) { this.medicacionPendiente = v; }
        public String getProximaMedicacion() { return proximaMedicacion; }
        public void setProximaMedicacion(String v) { this.proximaMedicacion = v; }
        public String getNotasEnfermeria() { return notasEnfermeria; }
        public void setNotasEnfermeria(String v) { this.notasEnfermeria = v; }
    }

    // =====================
    // F-36 – Perfil usuario
    // =====================

    public static class ActualizarPerfilRequest {
        private String nombreCompleto;
        private String telefono;
        private String correo;
        private String nuevaContrasena;
        private boolean notificacionesEmail;
        private boolean notificacionesSms;

        public String getNombreCompleto() { return nombreCompleto; }
        public void setNombreCompleto(String v) { this.nombreCompleto = v; }
        public String getTelefono() { return telefono; }
        public void setTelefono(String v) { this.telefono = v; }
        public String getCorreo() { return correo; }
        public void setCorreo(String v) { this.correo = v; }
        public String getNuevaContrasena() { return nuevaContrasena; }
        public void setNuevaContrasena(String v) { this.nuevaContrasena = v; }
        public boolean isNotificacionesEmail() { return notificacionesEmail; }
        public void setNotificacionesEmail(boolean v) { this.notificacionesEmail = v; }
        public boolean isNotificacionesSms() { return notificacionesSms; }
        public void setNotificacionesSms(boolean v) { this.notificacionesSms = v; }
    }

    public static class PerfilUsuarioDto {
        private Long id;
        private String nombreCompleto;
        private String correo;
        private String telefono;
        private String rol;
        private String tipoDocumento;
        private String numeroDocumento;
        private String fechaRegistro;
        private boolean notificacionesEmail;
        private boolean notificacionesSms;

        public Long getId() { return id; }
        public void setId(Long v) { this.id = v; }
        public String getNombreCompleto() { return nombreCompleto; }
        public void setNombreCompleto(String v) { this.nombreCompleto = v; }
        public String getCorreo() { return correo; }
        public void setCorreo(String v) { this.correo = v; }
        public String getTelefono() { return telefono; }
        public void setTelefono(String v) { this.telefono = v; }
        public String getRol() { return rol; }
        public void setRol(String v) { this.rol = v; }
        public String getTipoDocumento() { return tipoDocumento; }
        public void setTipoDocumento(String v) { this.tipoDocumento = v; }
        public String getNumeroDocumento() { return numeroDocumento; }
        public void setNumeroDocumento(String v) { this.numeroDocumento = v; }
        public String getFechaRegistro() { return fechaRegistro; }
        public void setFechaRegistro(String v) { this.fechaRegistro = v; }
        public boolean isNotificacionesEmail() { return notificacionesEmail; }
        public void setNotificacionesEmail(boolean v) { this.notificacionesEmail = v; }
        public boolean isNotificacionesSms() { return notificacionesSms; }
        public void setNotificacionesSms(boolean v) { this.notificacionesSms = v; }
    }
}
