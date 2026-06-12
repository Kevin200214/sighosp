package com.sighosp.controller;

import com.sighosp.dto.FarmaciaDtos.*;
import com.sighosp.entity.Usuario;
import com.sighosp.service.FarmaciaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/farmacia")
public class FarmaciaController {

    private final FarmaciaService service;

    public FarmaciaController(FarmaciaService service) {
        this.service = service;
    }

    /** F-29: Inventario de medicamentos */
    @GetMapping("/inventario")
    public ResponseEntity<List<MedicamentoResumen>> getInventario() {
        return ResponseEntity.ok(service.getInventario());
    }

    /** Crear medicamento */
    @PostMapping("/medicamentos")
    public ResponseEntity<MedicamentoResumen> crearMedicamento(
            @Valid @RequestBody CrearMedicamentoRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crearMedicamento(req));
    }

    /** Actualizar stock */
    @PutMapping("/medicamentos/stock")
    public ResponseEntity<MedicamentoResumen> actualizarStock(
            @Valid @RequestBody ActualizarStockRequest req) {
        return ResponseEntity.ok(service.actualizarStock(req));
    }

    /** F-30: Dispensar medicamento */
    @PostMapping("/dispensaciones")
    public ResponseEntity<DispensacionResumen> dispensar(
            @Valid @RequestBody DispensarRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.dispensar(req, getUsuarioActual().getId()));
    }

    /** Dispensaciones por paciente */
    @GetMapping("/dispensaciones/paciente/{pacienteId}")
    public ResponseEntity<List<DispensacionResumen>> getDispensacionesPaciente(
            @PathVariable Long pacienteId) {
        return ResponseEntity.ok(service.getDispensacionesPorPaciente(pacienteId));
    }

    /** Todas las dispensaciones */
    @GetMapping("/dispensaciones")
    public ResponseEntity<List<DispensacionResumen>> getTodasDispensaciones() {
        return ResponseEntity.ok(service.getTodasDispensaciones());
    }

    private Usuario getUsuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Usuario) auth.getPrincipal();
    }
}
