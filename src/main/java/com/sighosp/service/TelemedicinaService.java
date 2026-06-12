package com.sighosp.service;

import com.sighosp.dto.TelemedicinaDto.*;
import com.sighosp.entity.Cita;
import com.sighosp.entity.PerfilMedico;
import com.sighosp.repository.CitaRepository;
import com.sighosp.repository.PerfilMedicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Servicio de Telemedicina – Sprint 4 (F-24, F-25, F-26).
 */
@Service
public class TelemedicinaService {

    private final CitaRepository citaRepo;
    private final PerfilMedicoRepository perfilRepo;

    public TelemedicinaService(CitaRepository citaRepo, PerfilMedicoRepository perfilRepo) {
        this.citaRepo = citaRepo;
        this.perfilRepo = perfilRepo;
    }

    @Transactional(readOnly = true)
    public SalaEsperaResponse getSalaEspera(Long citaId, Long pacienteId) {
        Cita cita = citaRepo.findById(citaId)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada"));

        if (!cita.getPaciente().getId().equals(pacienteId))
            throw new RuntimeException("Acceso no autorizado a esta sala");

        if (cita.getModalidad() != Cita.ModalidadCita.TELEMEDICINA)
            throw new RuntimeException("Esta cita no es de telemedicina");

        PerfilMedico perfil = perfilRepo.findByUsuarioId(cita.getMedico().getId())
                .orElse(null);

        String especialidad = perfil != null ? perfil.getEspecialidad().name() : "MEDICINA_GENERAL";
        String codigoSala = "SALA-" + cita.getId() + "-" + cita.getCodigoConfirmacion();

        return new SalaEsperaResponse(
                cita.getId(),
                cita.getPaciente().getNombreCompleto(),
                cita.getMedico().getNombreCompleto(),
                especialidad,
                cita.getMedico().getAvatarUrl(),
                cita.getFechaCita(),
                cita.getHoraInicio(),
                cita.getEstado().name(),
                codigoSala
        );
    }

    @Transactional
    public SalaEsperaResponse iniciarConsulta(Long citaId, Long medicoId) {
        Cita cita = citaRepo.findById(citaId)
                .orElseThrow(() -> new RuntimeException("Cita no encontrada"));

        if (!cita.getMedico().getId().equals(medicoId))
            throw new RuntimeException("Solo el médico asignado puede iniciar la consulta");

        cita.setEstado(Cita.EstadoCita.EN_ATENCION);
        citaRepo.save(cita);

        PerfilMedico perfil = perfilRepo.findByUsuarioId(medicoId).orElse(null);
        String especialidad = perfil != null ? perfil.getEspecialidad().name() : "MEDICINA_GENERAL";
        String codigoSala = "SALA-" + cita.getId() + "-" + cita.getCodigoConfirmacion();

        return new SalaEsperaResponse(
                cita.getId(),
                cita.getPaciente().getNombreCompleto(),
                cita.getMedico().getNombreCompleto(),
                especialidad,
                cita.getMedico().getAvatarUrl(),
                cita.getFechaCita(),
                cita.getHoraInicio(),
                cita.getEstado().name(),
                codigoSala
        );
    }

    @Transactional(readOnly = true)
    public List<SalaEsperaResponse> getCitasTelemedicinaMedico(Long medicoId) {
        return citaRepo.findAll().stream()
                .filter(c -> c.getMedico().getId().equals(medicoId)
                        && c.getModalidad() == Cita.ModalidadCita.TELEMEDICINA
                        && (c.getEstado() == Cita.EstadoCita.CONFIRMADA
                            || c.getEstado() == Cita.EstadoCita.EN_ATENCION))
                .map(cita -> {
                    PerfilMedico perfil = perfilRepo.findByUsuarioId(medicoId).orElse(null);
                    String esp = perfil != null ? perfil.getEspecialidad().name() : "MEDICINA_GENERAL";
                    return new SalaEsperaResponse(cita.getId(),
                            cita.getPaciente().getNombreCompleto(),
                            cita.getMedico().getNombreCompleto(),
                            esp, cita.getMedico().getAvatarUrl(),
                            cita.getFechaCita(), cita.getHoraInicio(),
                            cita.getEstado().name(),
                            "SALA-" + cita.getId() + "-" + cita.getCodigoConfirmacion());
                })
                .collect(Collectors.toList());
    }
}
