package com.sighosp.controller;

import com.sighosp.dto.HceDtos.*;
import com.sighosp.entity.Usuario;
import com.sighosp.service.HceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador HCE y Prescripción – SIGHOSP Sprint 3.
 *
 * F-16  GET  /api/hce/paciente/{pacienteId}         → HCE completa (médico)
 * F-16  GET  /api/hce/episodio/{id}                 → Episodio individual
 * F-17  POST /api/hce/consulta                      → Registrar nueva consulta
 * F-18  GET  /api/hce/cie10?q=                      → Buscador CIE-10
 * F-19  POST /api/hce/signos-vitales                → Registrar signos vitales
 * F-20  POST /api/hce/prescripcion                  → Emitir prescripción
 * F-21  GET  /api/hce/prescripcion/{id}             → Ver prescripción
 * F-21  GET  /api/hce/prescripcion/mis-prescripciones → Lista del paciente
 * F-22  GET  /api/hce/mi-hce                        → HCE resumida (paciente)
 * F-23  GET  /api/hce/alertas/{pacienteId}          → Alertas clínicas
 */
@RestController
@RequestMapping("/api/hce")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class HceController {

    private final HceService hceService;

    public HceController(HceService hceService) {
        this.hceService = hceService;
    }

    /** F-16 – HCE completa de un paciente (solo médicos/enfermeros/admin) */
    @GetMapping("/paciente/{pacienteId}")
    @PreAuthorize("hasAnyRole('MEDICO','ENFERMERO','ADMINISTRADOR','AUDITOR_MEDICO')")
    public ResponseEntity<List<EpisodioDto>> obtenerHcePaciente(@PathVariable Long pacienteId) {
        return ResponseEntity.ok(hceService.obtenerHcePaciente(pacienteId, getUsuarioActual().getId()));
    }

    /** F-16 – Episodio individual */
    @GetMapping("/episodio/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<EpisodioDto> obtenerEpisodio(@PathVariable Long id) {
        return ResponseEntity.ok(hceService.obtenerEpisodio(id, getUsuarioActual().getId()));
    }

    /** F-17 – Registrar nueva consulta médica */
    @PostMapping("/consulta")
    @PreAuthorize("hasAnyRole('MEDICO','ENFERMERO')")
    public ResponseEntity<EpisodioDto> registrarConsulta(
            @Valid @RequestBody NuevaConsultaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(hceService.registrarConsulta(getUsuarioActual().getId(), request));
    }

    /** F-17 – Actualizar episodio existente */
    @PutMapping("/consulta/{id}")
    @PreAuthorize("hasAnyRole('MEDICO','ENFERMERO')")
    public ResponseEntity<EpisodioDto> actualizarConsulta(
            @PathVariable Long id,
            @Valid @RequestBody NuevaConsultaRequest request) {
        // Para Sprint 3 reutilizamos el endpoint de creación pasando el id en el body
        request.setCitaId(id);
        return ResponseEntity.ok(hceService.registrarConsulta(getUsuarioActual().getId(), request));
    }

    /** F-18 – Buscador CIE-10 */
    @GetMapping("/cie10")
    public ResponseEntity<List<Cie10Dto>> buscarCie10(@RequestParam String q) {
        return ResponseEntity.ok(hceService.buscarCie10(q));
    }

    /** F-19 – Registrar signos vitales */
    @PostMapping("/signos-vitales")
    @PreAuthorize("hasAnyRole('MEDICO','ENFERMERO')")
    public ResponseEntity<SignosVitalesDto> registrarSignosVitales(
            @Valid @RequestBody SignosVitalesRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(hceService.registrarSignosVitales(getUsuarioActual().getId(), request));
    }

    /** F-20 – Emitir prescripción médica */
    @PostMapping("/prescripcion")
    @PreAuthorize("hasRole('MEDICO')")
    public ResponseEntity<PrescripcionDto> emitirPrescripcion(
            @Valid @RequestBody PrescripcionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(hceService.emitirPrescripcion(getUsuarioActual().getId(), request));
    }

    /** F-21 – Ver prescripción por ID */
    @GetMapping("/prescripcion/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PrescripcionDto> obtenerPrescripcion(@PathVariable Long id) {
        return ResponseEntity.ok(hceService.obtenerPrescripcion(id, getUsuarioActual().getId()));
    }

    /** F-21 – Lista de prescripciones del paciente autenticado */
    @GetMapping("/mis-prescripciones")
    @PreAuthorize("hasRole('PACIENTE')")
    public ResponseEntity<List<PrescripcionDto>> misPrescripciones() {
        return ResponseEntity.ok(hceService.listarPrescripcionesPaciente(getUsuarioActual().getId()));
    }

    /** F-22 – HCE resumida para el paciente (solo lectura) */
    @GetMapping("/mi-hce")
    @PreAuthorize("hasRole('PACIENTE')")
    public ResponseEntity<HceResumidaDto> miHce() {
        return ResponseEntity.ok(hceService.obtenerHceResumida(getUsuarioActual().getId()));
    }

    /** F-23 – Alertas clínicas de un paciente */
    @GetMapping("/alertas/{pacienteId}")
    @PreAuthorize("hasAnyRole('MEDICO','ENFERMERO','ADMINISTRADOR')")
    public ResponseEntity<List<AlertaClinicaDto>> obtenerAlertas(@PathVariable Long pacienteId) {
        return ResponseEntity.ok(hceService.obtenerAlertas(pacienteId));
    }

    private Usuario getUsuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Usuario) auth.getPrincipal();
    }
}
