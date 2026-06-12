package com.sighosp.controller;

import com.sighosp.dto.TelemedicinaDto.*;
import com.sighosp.entity.Usuario;
import com.sighosp.service.TelemedicinaService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/telemedicina")
public class TelemedicinaController {

    private final TelemedicinaService service;

    public TelemedicinaController(TelemedicinaService service) {
        this.service = service;
    }

    /** F-24: Sala de espera del paciente */
    @GetMapping("/sala-espera/{citaId}")
    public ResponseEntity<SalaEsperaResponse> getSalaEspera(@PathVariable Long citaId) {
        return ResponseEntity.ok(service.getSalaEspera(citaId, getUsuarioActual().getId()));
    }

    /** F-25: El médico inicia la consulta */
    @PostMapping("/iniciar/{citaId}")
    public ResponseEntity<SalaEsperaResponse> iniciarConsulta(@PathVariable Long citaId) {
        return ResponseEntity.ok(service.iniciarConsulta(citaId, getUsuarioActual().getId()));
    }

    /** Citas de telemedicina del médico */
    @GetMapping("/mis-consultas")
    public ResponseEntity<List<SalaEsperaResponse>> getMisConsultas() {
        return ResponseEntity.ok(service.getCitasTelemedicinaMedico(getUsuarioActual().getId()));
    }

    private Usuario getUsuarioActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return (Usuario) auth.getPrincipal();
    }
}
