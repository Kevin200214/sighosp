package com.sighosp.controller;

import com.sighosp.dto.DashboardDtos.*;
import com.sighosp.dto.FacturaDtos.KpiAdminDto;
import com.sighosp.entity.Usuario;
import com.sighosp.service.DashboardService;
import com.sighosp.service.FacturacionService;
import com.sighosp.service.UsuarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador de Dashboards por Rol – SIGHOSP Sprint 1.
 *
 * Sprint 1:
 * - F-04: GET /api/dashboard/paciente   → Dashboard Principal – Paciente
 * - F-05: GET /api/dashboard/medico     → Dashboard Principal – Médico
 * - F-06: Menú lateral incluido en la respuesta del dashboard (modulosMenu)
 * - F-07: Protección de rutas con @PreAuthorize + JWT
 */
@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class DashboardController {

    private final DashboardService dashboardService;
    private final UsuarioService usuarioService;
    private final FacturacionService facturacionService;

    public DashboardController(DashboardService dashboardService,
                               UsuarioService usuarioService,
                               FacturacionService facturacionService) {
        this.dashboardService = dashboardService;
        this.usuarioService = usuarioService;
        this.facturacionService = facturacionService;
    }

    /**
     * F-04 – Dashboard Principal – Paciente.
     * GET /api/dashboard/paciente
     *
     * Muestra:
     * - Tarjeta: próxima cita
     * - Tarjeta: último resultado de laboratorio
     * - Tarjeta: medicamentos activos
     * - Lista de módulos para el menú lateral
     *
     * Solo accesible para usuarios con rol PACIENTE (F-07).
     */
    @GetMapping("/paciente")
    @PreAuthorize("hasRole('PACIENTE')")
    public ResponseEntity<DashboardPacienteDto> dashboardPaciente() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Usuario usuario = (Usuario) auth.getPrincipal();

        DashboardPacienteDto dashboard =
                dashboardService.getDashboardPaciente(usuario.getNombreCompleto());

        return ResponseEntity.ok(dashboard);
    }

    /**
     * F-05 – Dashboard Principal – Médico.
     * GET /api/dashboard/medico
     *
     * Muestra:
     * - Citas del día con estados
     * - Alertas clínicas activas
     * - Pacientes en espera
     * - Acceso rápido a HCE e historia clínica (modulosMenu)
     *
     * Solo accesible para usuarios con rol MEDICO (F-07).
     */
    @GetMapping("/medico")
    @PreAuthorize("hasRole('MEDICO')")
    public ResponseEntity<DashboardMedicoDto> dashboardMedico() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Usuario usuario = (Usuario) auth.getPrincipal();

        DashboardMedicoDto dashboard =
                dashboardService.getDashboardMedico(usuario.getNombreCompleto());

        return ResponseEntity.ok(dashboard);
    }

    /**
     * Dashboard Enfermero (base para Sprint 2+).
     * GET /api/dashboard/enfermero
     */
    @GetMapping("/enfermero")
    @PreAuthorize("hasRole('ENFERMERO')")
    public ResponseEntity<?> dashboardEnfermero() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Usuario usuario = (Usuario) auth.getPrincipal();
        return ResponseEntity.ok(java.util.Map.of(
            "mensaje", "Dashboard de Enfermería – Próximamente",
            "nombreUsuario", usuario.getNombreCompleto(),
            "rol", usuario.getRol()
        ));
    }

    /**
     * F-33 Sprint 5 – Dashboard Administrativo con KPIs reales.
     * GET /api/dashboard/administrativo
     */
    @GetMapping("/administrativo")
    @PreAuthorize("hasAnyRole('ADMINISTRATIVO', 'ADMINISTRADOR')")
    public ResponseEntity<KpiAdminDto> dashboardAdministrativo() {
        return ResponseEntity.ok(facturacionService.getKpiAdmin());
    }

    /**
     * Dashboard Farmacéutico – Sprint 4.
     * GET /api/dashboard/farmaceutico
     */
    @GetMapping("/farmaceutico")
    @PreAuthorize("hasRole('FARMACEUTICO')")
    public ResponseEntity<?> dashboardFarmaceutico() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Usuario usuario = (Usuario) auth.getPrincipal();
        return ResponseEntity.ok(java.util.Map.of(
            "mensaje", "Dashboard de Farmacia",
            "nombreUsuario", usuario.getNombreCompleto(),
            "rol", usuario.getRol(),
            "modulosMenu", java.util.List.of(
                java.util.Map.of("nombre","Inicio","icono","home","ruta","/farmacia.html","activo",true,"disponible",true),
                java.util.Map.of("nombre","Inventario","icono","pills","ruta","/farmacia.html","activo",false,"disponible",true),
                java.util.Map.of("nombre","Dispensaciones","icono","receipt","ruta","/farmacia.html","activo",false,"disponible",true)
            )
        ));
    }

    /**
     * Dashboard Laboratorista – Sprint 4.
     * GET /api/dashboard/laboratorista
     */
    @GetMapping("/laboratorista")
    @PreAuthorize("hasRole('LABORATORISTA')")
    public ResponseEntity<?> dashboardLaboratorista() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Usuario usuario = (Usuario) auth.getPrincipal();
        return ResponseEntity.ok(java.util.Map.of(
            "mensaje", "Dashboard de Laboratorio",
            "nombreUsuario", usuario.getNombreCompleto(),
            "rol", usuario.getRol(),
            "modulosMenu", java.util.List.of(
                java.util.Map.of("nombre","Inicio","icono","home","ruta","/laboratorio-resultados.html","activo",true,"disponible",true),
                java.util.Map.of("nombre","Cola de órdenes","icono","flask","ruta","/laboratorio-resultados.html","activo",false,"disponible",true)
            )
        ));
    }
}
