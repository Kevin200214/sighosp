package com.sighosp.controller;

import com.sighosp.dto.CitaDtos.*;
import com.sighosp.entity.Usuario;
import com.sighosp.service.CitaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Controlador de Citas Médicas – SIGHOSP Sprint 2.
 *
 * F-08  GET  /api/citas/medicos?especialidad=
 * F-09  GET  /api/citas/slots?medicoId=&fecha=
 * F-09  POST /api/citas/agendar
 * F-10  GET  /api/citas/mis-citas
 * F-11  PUT  /api/citas/{id}/cancelar
 * F-11  PUT  /api/citas/{id}/reagendar
 * F-12  GET  /api/citas/agenda-semana?fechaInicio=
 * F-13  GET  /api/citas/{id}
 * F-13  PUT  /api/citas/{id}/estado
 * F-14  GET  /api/citas/{id}/confirmacion (re-envío simulado)
 * F-15  GET  /api/citas/disponibilidad
 * F-15  POST /api/citas/disponibilidad
 */
@RestController
@RequestMapping("/api/citas")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class CitaController {

    private final CitaService citaService;

    public CitaController(CitaService citaService) {
        this.citaService = citaService;
    }

    /** F-08 – Buscar médicos (filtro opcional por especialidad) */
    @GetMapping("/medicos")
    public ResponseEntity<List<MedicoDisponibleDto>> buscarMedicos(
            @RequestParam(required = false) String especialidad) {
        return ResponseEntity.ok(citaService.buscarMedicos(especialidad));
    }

    /** F-08 – Lista de especialidades disponibles */
    @GetMapping("/especialidades")
    public ResponseEntity<?> listarEspecialidades() {
        var esp = java.util.Arrays.stream(com.sighosp.entity.Especialidad.values())
                .map(e -> Map.of("valor", e.name(), "nombre", e.getNombre()))
                .toList();
        return ResponseEntity.ok(esp);
    }

    /** F-09 – Slots disponibles de un médico en una fecha */
    @GetMapping("/slots")
    public ResponseEntity<List<SlotDisponibleDto>> obtenerSlots(
            @RequestParam Long medicoId,
            @RequestParam String fecha) {
        return ResponseEntity.ok(citaService.obtenerSlotsDisponibles(medicoId, fecha));
    }

    /** F-09 – Agendar nueva cita (solo PACIENTE y ADMINISTRATIVO) */
    @PostMapping("/agendar")
    @PreAuthorize("hasAnyRole('PACIENTE','ADMINISTRATIVO','ADMINISTRADOR')")
    public ResponseEntity<ConfirmacionCitaDto> agendarCita(
            @Valid @RequestBody AgendarCitaRequest request) {
        Usuario usuario = getUsuarioActual();
        ConfirmacionCitaDto confirmacion = citaService.agendarCita(usuario.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(confirmacion);
    }

    /** F-10 – Listar citas del paciente autenticado */
    @GetMapping("/mis-citas")
    @PreAuthorize("hasRole('PACIENTE')")
    public ResponseEntity<List<CitaResumenDto>> misCitas() {
        return ResponseEntity.ok(citaService.listarCitasPaciente(getUsuarioActual().getId()));
    }

    /** F-11 – Cancelar cita */
    @PutMapping("/{id}/cancelar")
    @PreAuthorize("hasAnyRole('PACIENTE','MEDICO','ADMINISTRATIVO','ADMINISTRADOR')")
    public ResponseEntity<CitaResumenDto> cancelarCita(
            @PathVariable Long id,
            @Valid @RequestBody CancelarCitaRequest request) {
        return ResponseEntity.ok(citaService.cancelarCita(id, getUsuarioActual().getId(),
                request.getMotivoCancelacion()));
    }

    /** F-11 – Reagendar cita */
    @PutMapping("/{id}/reagendar")
    @PreAuthorize("hasAnyRole('PACIENTE','ADMINISTRATIVO','ADMINISTRADOR')")
    public ResponseEntity<CitaResumenDto> reagendarCita(
            @PathVariable Long id,
            @Valid @RequestBody reagendarCitaRequest request) {
        return ResponseEntity.ok(citaService.reagendarCita(id, getUsuarioActual().getId(),
                request.getNuevaFecha(), request.getNuevaHora()));
    }

    /** F-12 – Agenda semanal del médico */
    @GetMapping("/agenda-semana")
    @PreAuthorize("hasAnyRole('MEDICO','ENFERMERO','ADMINISTRATIVO','ADMINISTRADOR')")
    public ResponseEntity<AgendaSemanaDto> agendaSemana(
            @RequestParam(required = false) String fechaInicio) {
        if (fechaInicio == null) {
            // Si no se proporciona fecha, usar el lunes de la semana actual
            LocalDate hoy = LocalDate.now();
            fechaInicio = hoy.with(java.time.DayOfWeek.MONDAY).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        }
        return ResponseEntity.ok(citaService.agendaSemanal(getUsuarioActual().getId(), fechaInicio));
    }

    /** F-13 – Detalle de una cita */
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CitaResumenDto> detalleCita(@PathVariable Long id) {
        return ResponseEntity.ok(citaService.detalleCita(id, getUsuarioActual().getId()));
    }

    /** F-13 – Cambiar estado de cita (médico) */
    @PutMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('MEDICO','ENFERMERO','ADMINISTRATIVO','ADMINISTRADOR')")
    public ResponseEntity<CitaResumenDto> cambiarEstado(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        String nuevoEstado = body.get("estado");
        if (nuevoEstado == null) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(citaService.cambiarEstadoCita(id, getUsuarioActual().getId(), nuevoEstado));
    }

    /** F-14 – Re-enviar confirmación simulada */
    @GetMapping("/{id}/confirmacion")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> reenviarConfirmacion(@PathVariable Long id) {
        CitaResumenDto cita = citaService.detalleCita(id, getUsuarioActual().getId());
        return ResponseEntity.ok(Map.of(
            "mensaje", "Confirmación re-enviada al correo del paciente (simulación)",
            "codigoConfirmacion", cita.getCodigoConfirmacion(),
            "fechaCita", cita.getFechaCita(),
            "horaInicio", cita.getHoraInicio()
        ));
    }

    /** F-15 – Obtener disponibilidad del médico autenticado */
    @GetMapping("/disponibilidad")
    @PreAuthorize("hasAnyRole('MEDICO','ENFERMERO')")
    public ResponseEntity<List<DisponibilidadDto>> obtenerDisponibilidad() {
        return ResponseEntity.ok(citaService.obtenerDisponibilidad(getUsuarioActual().getId()));
    }

    /** F-15 – Guardar configuración de disponibilidad */
    @PostMapping("/disponibilidad")
    @PreAuthorize("hasAnyRole('MEDICO','ENFERMERO')")
    public ResponseEntity<List<DisponibilidadDto>> guardarDisponibilidad(
            @RequestBody List<ConfigDisponibilidadRequest> configs) {
        return ResponseEntity.ok(citaService.guardarDisponibilidad(getUsuarioActual().getId(), configs));
    }

    // Helper: obtener usuario autenticado desde el contexto de seguridad
    private Usuario getUsuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Usuario) auth.getPrincipal();
    }
}
