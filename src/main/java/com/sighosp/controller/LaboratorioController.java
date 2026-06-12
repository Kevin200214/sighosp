package com.sighosp.controller;

import com.sighosp.dto.LaboratorioDtos.*;
import com.sighosp.entity.Usuario;
import com.sighosp.service.LaboratorioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/laboratorio")
public class LaboratorioController {

    private final LaboratorioService service;

    public LaboratorioController(LaboratorioService service) {
        this.service = service;
    }

    /** F-27: El médico crea una orden de laboratorio */
    @PostMapping("/ordenes")
    public ResponseEntity<OrdenDetalle> crearOrden(@Valid @RequestBody CrearOrdenRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.crearOrden(req, getUsuarioActual().getId()));
    }

    /** F-28: El laboratorista registra un resultado */
    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('LABORATORISTA', 'ADMINISTRADOR')")
    @PutMapping("/resultados/{resultadoId}")
    public ResponseEntity<ResultadoResumen> registrarResultado(
            @PathVariable Long resultadoId,
            @Valid @RequestBody RegistrarResultadoRequest req) {
        return ResponseEntity.ok(service.registrarResultado(req, getUsuarioActual().getId()));
    }

    /** Órdenes del paciente autenticado */
    @GetMapping("/ordenes/mis-ordenes")
    public ResponseEntity<List<OrdenResumen>> getMisOrdenes() {
        return ResponseEntity.ok(service.getOrdenesPaciente(getUsuarioActual().getId()));
    }

    /** Órdenes del médico autenticado */
    @GetMapping("/ordenes/mis-solicitudes")
    public ResponseEntity<List<OrdenResumen>> getMisSolicitudes() {
        return ResponseEntity.ok(service.getOrdenesMedico(getUsuarioActual().getId()));
    }

    /** Todas las órdenes (laboratorista/admin) */
    @GetMapping("/ordenes")
    public ResponseEntity<List<OrdenResumen>> getTodasOrdenes() {
        return ResponseEntity.ok(service.getTodasOrdenes());
    }

    /** Detalle de una orden */
    @GetMapping("/ordenes/{id}")
    public ResponseEntity<OrdenDetalle> getOrden(@PathVariable Long id) {
        return ResponseEntity.ok(service.getOrdenDetalle(id));
    }

    private Usuario getUsuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Usuario) auth.getPrincipal();
    }
}
