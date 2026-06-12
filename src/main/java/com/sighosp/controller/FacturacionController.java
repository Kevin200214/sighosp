package com.sighosp.controller;

import com.sighosp.dto.FacturaDtos.*;
import com.sighosp.entity.Usuario;
import com.sighosp.service.FacturacionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador de Facturación y Sprint 5 – SIGHOSP.
 *
 * F-32  POST /api/facturacion/generar                    → Generar factura del episodio
 * F-32  GET  /api/facturacion/{id}                       → Ver factura (con control de propiedad)
 * F-32  GET  /api/facturacion/mis-facturas               → Facturas del paciente autenticado
 * F-32  GET  /api/facturacion/paciente/{pacienteId}      → Facturas de un paciente (personal clínico)
 * F-32  PUT  /api/facturacion/{id}/pagar                 → Marcar como pagada
 * F-32  PUT  /api/facturacion/{id}/anular                → Anular factura
 * F-33  GET  /api/facturacion/admin/kpis                 → KPIs para dashboard admin
 * F-34  GET  /api/facturacion/enfermeria/turno           → Tablero de turno enfermería
 * F-36  GET  /api/usuario/perfil                         → Perfil del usuario autenticado
 * F-36  PUT  /api/usuario/perfil                         → Actualizar perfil + contraseña
 *
 * FIX #5: obtenerFactura pasa el rol del usuario al servicio para que éste
 *         verifique que un PACIENTE solo pueda ver sus propias facturas.
 */
@RestController
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class FacturacionController {

    private final FacturacionService facturacionService;

    public FacturacionController(FacturacionService facturacionService) {
        this.facturacionService = facturacionService;
    }

    // =====================================================
    // F-32 – Facturación del Episodio
    // =====================================================

    @PostMapping("/api/facturacion/generar")
    @PreAuthorize("hasAnyRole('MEDICO','ADMINISTRATIVO','ADMINISTRADOR')")
    public ResponseEntity<FacturaDto> generarFactura(
            @Valid @RequestBody GenerarFacturaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(facturacionService.generarFactura(getUsuarioActual().getId(), request));
    }

    /**
     * FIX #5: pasa el rol del usuario autenticado al servicio para verificar
     * que un PACIENTE solo pueda consultar sus propias facturas.
     */
    @GetMapping("/api/facturacion/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<FacturaDto> obtenerFactura(@PathVariable Long id) {
        Usuario u = getUsuarioActual();
        return ResponseEntity.ok(
            facturacionService.obtenerFactura(id, u.getId(), u.getRol().name()));
    }

    @GetMapping("/api/facturacion/mis-facturas")
    @PreAuthorize("hasRole('PACIENTE')")
    public ResponseEntity<List<FacturaDto>> misFacturas() {
        return ResponseEntity.ok(
            facturacionService.listarFacturasPaciente(getUsuarioActual().getId()));
    }

    @GetMapping("/api/facturacion/paciente/{pacienteId}")
    @PreAuthorize("hasAnyRole('MEDICO','ADMINISTRATIVO','ADMINISTRADOR')")
    public ResponseEntity<List<FacturaDto>> facturasPaciente(@PathVariable Long pacienteId) {
        return ResponseEntity.ok(facturacionService.listarFacturasPaciente(pacienteId));
    }

    @PutMapping("/api/facturacion/{id}/pagar")
    @PreAuthorize("hasAnyRole('ADMINISTRATIVO','ADMINISTRADOR')")
    public ResponseEntity<FacturaDto> pagarFactura(@PathVariable Long id) {
        return ResponseEntity.ok(facturacionService.pagarFactura(id));
    }

    @PutMapping("/api/facturacion/{id}/anular")
    @PreAuthorize("hasAnyRole('ADMINISTRATIVO','ADMINISTRADOR')")
    public ResponseEntity<FacturaDto> anularFactura(@PathVariable Long id) {
        return ResponseEntity.ok(facturacionService.anularFactura(id));
    }

    // =====================================================
    // F-33 – Dashboard Administrador (KPIs reales)
    // =====================================================

    @GetMapping("/api/facturacion/admin/kpis")
    @PreAuthorize("hasAnyRole('ADMINISTRATIVO','ADMINISTRADOR')")
    public ResponseEntity<KpiAdminDto> kpisAdmin() {
        return ResponseEntity.ok(facturacionService.getKpiAdmin());
    }

    // =====================================================
    // F-34 – Tablero de Turno de Enfermería
    // =====================================================

    @GetMapping("/api/facturacion/enfermeria/turno")
    @PreAuthorize("hasAnyRole('ENFERMERO','MEDICO','ADMINISTRADOR')")
    public ResponseEntity<List<PacienteTurnoDto>> tableroEnfermeria() {
        return ResponseEntity.ok(facturacionService.getTablonEnfermeria());
    }

    // =====================================================
    // F-36 – Perfil de Usuario y Configuración
    // =====================================================

    @GetMapping("/api/usuario/perfil")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PerfilUsuarioDto> obtenerPerfil() {
        return ResponseEntity.ok(
            facturacionService.getPerfil(getUsuarioActual().getId()));
    }

    @PutMapping("/api/usuario/perfil")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PerfilUsuarioDto> actualizarPerfil(
            @RequestBody ActualizarPerfilRequest request) {
        return ResponseEntity.ok(
            facturacionService.actualizarPerfil(getUsuarioActual().getId(), request));
    }

    // =====================================================
    // Manejo de errores de negocio
    // =====================================================

    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<String> handleSecurity(SecurityException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> handleState(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
    }

    // =====================================================
    // Helper privado
    // =====================================================

    private Usuario getUsuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Usuario) auth.getPrincipal();
    }
}
