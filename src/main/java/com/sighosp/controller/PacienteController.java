package com.sighosp.controller;

import com.sighosp.entity.Role;
import com.sighosp.entity.Usuario;
import com.sighosp.repository.UsuarioRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Endpoint de búsqueda de pacientes para uso interno del médico.
 * Sprint 4 – búsqueda por nombre o documento.
 *
 * GET /api/pacientes/buscar?q=nombre_o_documento
 * GET /api/pacientes/{id}
 */
@RestController
@RequestMapping("/api/pacientes")
public class PacienteController {

    private final UsuarioRepository usuarioRepository;

    public PacienteController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Busca pacientes por nombre completo o número de documento.
     * Devuelve solo los campos mínimos necesarios para el selector.
     */
    @GetMapping("/buscar")
    @PreAuthorize("hasAnyRole('MEDICO','ENFERMERO','ADMINISTRATIVO','ADMINISTRADOR','FARMACEUTICO')")
    public ResponseEntity<List<Map<String, Object>>> buscarPacientes(
            @RequestParam(value = "q", defaultValue = "") String q) {

        List<Usuario> resultado;

        if (q.isBlank()) {
            // Sin filtro: devolver los primeros 20 pacientes activos
            resultado = usuarioRepository.findByRolAndActivoTrue(Role.PACIENTE)
                    .stream().limit(20).collect(Collectors.toList());
        } else if (q.matches("\\d+")) {
            // Si es numérico → buscar por documento
            resultado = usuarioRepository.findByRolAndNumeroDocumentoContaining(Role.PACIENTE, q);
        } else {
            // Buscar por nombre
            resultado = usuarioRepository
                    .findByRolAndNombreCompletoContainingIgnoreCaseAndActivoTrue(Role.PACIENTE, q);
        }

        List<Map<String, Object>> respuesta = resultado.stream()
                .map(p -> Map.<String, Object>of(
                        "id",              p.getId(),
                        "nombreCompleto",  p.getNombreCompleto(),
                        "tipoDocumento",   p.getTipoDocumento().name(),
                        "numeroDocumento", p.getNumeroDocumento(),
                        "correo",          p.getCorreo(),
                        "telefono",        p.getTelefono()
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(respuesta);
    }

    /**
     * Obtiene los datos básicos de un paciente por ID.
     * Útil para pre-cargar el selector cuando llega pacienteId por URL.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('MEDICO','ENFERMERO','ADMINISTRATIVO','ADMINISTRADOR','FARMACEUTICO')")
    public ResponseEntity<?> obtenerPaciente(@PathVariable Long id) {
        return usuarioRepository.findById(id)
                .filter(u -> u.getRol() == Role.PACIENTE)
                .map(p -> ResponseEntity.ok(Map.<String, Object>of(
                        "id",              p.getId(),
                        "nombreCompleto",  p.getNombreCompleto(),
                        "tipoDocumento",   p.getTipoDocumento().name(),
                        "numeroDocumento", p.getNumeroDocumento(),
                        "correo",          p.getCorreo(),
                        "telefono",        p.getTelefono()
                )))
                .orElse(ResponseEntity.notFound().build());
    }
}
