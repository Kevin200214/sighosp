package com.sighosp.service;

import com.sighosp.dto.CitaDtos.*;
import com.sighosp.entity.*;
import com.sighosp.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Servicio principal del módulo de Citas – Sprint 2.
 *
 * F-08: Buscar médico por especialidad
 * F-09: Agendar cita con validación de disponibilidad
 * F-10: Listar citas del paciente
 * F-11: Cancelar / Reagendar cita
 * F-12: Agenda semanal del médico
 * F-13: Detalle de cita
 * F-14: Notificación simulada de confirmación
 * F-15: Configurar disponibilidad médica
 */
@Service
public class CitaService {

    private static final Logger log = LoggerFactory.getLogger(CitaService.class);
    private static final DateTimeFormatter FMT_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter FMT_TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter FMT_DATETIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final CitaRepository citaRepository;
    private final PerfilMedicoRepository perfilMedicoRepository;
    private final DisponibilidadMedicaRepository disponibilidadRepository;
    private final UsuarioRepository usuarioRepository;

    public CitaService(CitaRepository citaRepository,
                       PerfilMedicoRepository perfilMedicoRepository,
                       DisponibilidadMedicaRepository disponibilidadRepository,
                       UsuarioRepository usuarioRepository) {
        this.citaRepository = citaRepository;
        this.perfilMedicoRepository = perfilMedicoRepository;
        this.disponibilidadRepository = disponibilidadRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // ====================================================
    // F-08: Buscar médicos por especialidad
    // ====================================================
    public List<MedicoDisponibleDto> buscarMedicos(String especialidadStr) {
        List<PerfilMedico> perfiles;
        if (especialidadStr != null && !especialidadStr.isBlank()) {
            try {
                Especialidad esp = Especialidad.valueOf(especialidadStr.toUpperCase());
                perfiles = perfilMedicoRepository.findByEspecialidad(esp);
            } catch (IllegalArgumentException e) {
                perfiles = perfilMedicoRepository.findAllActivos();
            }
        } else {
            perfiles = perfilMedicoRepository.findAllActivos();
        }
        return perfiles.stream().map(this::toMedicoDto).toList();
    }

    private MedicoDisponibleDto toMedicoDto(PerfilMedico pm) {
        MedicoDisponibleDto dto = new MedicoDisponibleDto();
        dto.setId(pm.getUsuario().getId());
        dto.setNombreCompleto(pm.getUsuario().getNombreCompleto());
        dto.setEspecialidad(pm.getEspecialidad().name());
        dto.setEspecialidadNombre(pm.getEspecialidad().getNombre());
        dto.setAceptaTelemedicina(pm.isAceptaTelemedicina());
        dto.setDuracionCitaMin(pm.getDuracionCitaMin());
        dto.setDescripcion(pm.getDescripcion());
        return dto;
    }

    // ====================================================
    // F-09: Obtener slots disponibles de un médico
    // ====================================================
    public List<SlotDisponibleDto> obtenerSlotsDisponibles(Long medicoId, String fechaStr) {
        LocalDate fecha = LocalDate.parse(fechaStr, FMT_DATE);

        // No permitir fechas pasadas
        if (fecha.isBefore(LocalDate.now())) {
            return Collections.emptyList();
        }

        DayOfWeek dia = fecha.getDayOfWeek();
        List<DisponibilidadMedica> disponibilidades =
                disponibilidadRepository.findByMedicoIdAndDiaSemanaAndActivoTrue(medicoId, dia);

        if (disponibilidades.isEmpty()) return Collections.emptyList();

        PerfilMedico perfil = perfilMedicoRepository.findByUsuarioId(medicoId)
                .orElse(null);
        int duracion = perfil != null ? perfil.getDuracionCitaMin() : 30;

        List<SlotDisponibleDto> slots = new ArrayList<>();
        for (DisponibilidadMedica disp : disponibilidades) {
            LocalTime cursor = disp.getHoraInicio();
            while (!cursor.plusMinutes(duracion).isAfter(disp.getHoraFin())) {
                LocalTime fin = cursor.plusMinutes(duracion);
                boolean ocupado = citaRepository.existeSlotOcupado(medicoId, fecha, cursor);
                slots.add(new SlotDisponibleDto(
                        fechaStr, cursor.format(FMT_TIME), fin.format(FMT_TIME), !ocupado));
                cursor = fin;
            }
        }
        return slots;
    }

    // ====================================================
    // F-09: Agendar cita
    // ====================================================
    @Transactional
    public ConfirmacionCitaDto agendarCita(Long pacienteId, AgendarCitaRequest req) {
        // Validar paciente
        Usuario paciente = usuarioRepository.findById(pacienteId)
                .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado"));

        // Validar médico
        Usuario medico = usuarioRepository.findById(req.getMedicoId())
                .filter(u -> u.getRol() == Role.MEDICO || u.getRol() == Role.ENFERMERO)
                .orElseThrow(() -> new IllegalArgumentException("Médico no encontrado o inactivo"));

        LocalDate fecha = LocalDate.parse(req.getFechaCita(), FMT_DATE);
        LocalTime hora  = LocalTime.parse(req.getHoraInicio(), FMT_TIME);

        // Validar fecha futura
        if (fecha.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("No se puede agendar citas en fechas pasadas.");
        }

        // Validar disponibilidad del médico en ese día
        DayOfWeek dia = fecha.getDayOfWeek();
        List<DisponibilidadMedica> disponibilidades =
                disponibilidadRepository.findByMedicoIdAndDiaSemanaAndActivoTrue(medico.getId(), dia);
        if (disponibilidades.isEmpty()) {
            throw new IllegalArgumentException("El médico no tiene disponibilidad el " + dia.name() + ".");
        }

        boolean dentroDeDisponibilidad = disponibilidades.stream().anyMatch(d ->
                !hora.isBefore(d.getHoraInicio()) && hora.isBefore(d.getHoraFin()));
        if (!dentroDeDisponibilidad) {
            throw new IllegalArgumentException("El horario seleccionado está fuera de la disponibilidad del médico.");
        }

        // Validar que el slot no esté ocupado
        if (citaRepository.existeSlotOcupado(medico.getId(), fecha, hora)) {
            throw new IllegalArgumentException("El horario seleccionado ya está ocupado. Elige otro.");
        }

        // Calcular hora fin
        PerfilMedico perfil = perfilMedicoRepository.findByUsuarioId(medico.getId()).orElse(null);
        int duracion = perfil != null ? perfil.getDuracionCitaMin() : 30;
        LocalTime horaFin = hora.plusMinutes(duracion);

        // Crear cita
        Cita cita = new Cita();
        cita.setPaciente(paciente);
        cita.setMedico(medico);
        cita.setFechaCita(fecha);
        cita.setHoraInicio(hora);
        cita.setHoraFin(horaFin);
        cita.setModalidad(req.getModalidad());
        cita.setMotivoConsulta(req.getMotivoConsulta());
        cita.setPrioridad(req.getPrioridad() != null ? req.getPrioridad() : Cita.PrioridadCita.NORMAL);
        cita.setEstado(Cita.EstadoCita.CONFIRMADA);
        cita = citaRepository.save(cita);

        log.info("Cita agendada: {} | Paciente: {} | Médico: {} | Fecha: {} {}",
                cita.getCodigoConfirmacion(), paciente.getNombreCompleto(),
                medico.getNombreCompleto(), fecha, hora);

        // F-14: Simular notificación
        String notificacion = simularNotificacion(cita, paciente, medico, perfil);
        cita.setNotificacionEnviada(true);
        citaRepository.save(cita);

        // Construir respuesta
        ConfirmacionCitaDto resp = new ConfirmacionCitaDto();
        resp.setId(cita.getId());
        resp.setCodigoConfirmacion(cita.getCodigoConfirmacion());
        resp.setMensaje("¡Cita agendada exitosamente! Guarda tu código de confirmación.");
        resp.setFechaCita(fecha.format(FMT_DATE));
        resp.setHoraInicio(hora.format(FMT_TIME));
        resp.setNombreMedico(medico.getNombreCompleto());
        resp.setEspecialidad(perfil != null ? perfil.getEspecialidad().getNombre() : "");
        resp.setModalidad(req.getModalidad().name());
        resp.setMotivoConsulta(req.getMotivoConsulta());
        resp.setNotificacionSimulada(notificacion);
        return resp;
    }

    // F-14: Simula el envío de correo de confirmación
    private String simularNotificacion(Cita cita, Usuario paciente, Usuario medico, PerfilMedico perfil) {
        String especialidad = perfil != null ? perfil.getEspecialidad().getNombre() : "Medicina General";
        String msg = String.format(
            "[SIMULACIÓN CORREO] Para: %s <%s>\n" +
            "Asunto: Confirmación de cita SIGHOSP – Código %s\n" +
            "Fecha: %s a las %s | Médico: %s (%s) | Modalidad: %s",
            paciente.getNombreCompleto(), paciente.getCorreo(),
            cita.getCodigoConfirmacion(),
            cita.getFechaCita(), cita.getHoraInicio().format(FMT_TIME),
            medico.getNombreCompleto(), especialidad,
            cita.getModalidad().name()
        );
        log.info(msg);
        return msg;
    }

    // ====================================================
    // F-10: Listar citas del paciente
    // ====================================================
    public List<CitaResumenDto> listarCitasPaciente(Long pacienteId) {
        return citaRepository.findByPacienteIdOrderByFechaCitaDescHoraInicioDesc(pacienteId)
                .stream().map(this::toCitaResumen).toList();
    }

    // ====================================================
    // F-11: Cancelar cita
    // ====================================================
    @Transactional
    public CitaResumenDto cancelarCita(Long citaId, Long solicitanteId, String motivo) {
        Cita cita = citaRepository.findById(citaId)
                .orElseThrow(() -> new IllegalArgumentException("Cita no encontrada"));

        // Verificar que sea el paciente o un médico/admin
        boolean esPaciente = cita.getPaciente().getId().equals(solicitanteId);
        boolean esMedico   = cita.getMedico().getId().equals(solicitanteId);
        Usuario solicitante = usuarioRepository.findById(solicitanteId).orElseThrow();
        boolean esAdmin = solicitante.getRol() == Role.ADMINISTRATIVO || solicitante.getRol() == Role.ADMINISTRADOR;

        if (!esPaciente && !esMedico && !esAdmin) {
            throw new SecurityException("No tienes permiso para cancelar esta cita.");
        }

        if (cita.getEstado() == Cita.EstadoCita.CANCELADA) {
            throw new IllegalStateException("La cita ya está cancelada.");
        }
        if (cita.getEstado() == Cita.EstadoCita.COMPLETADA) {
            throw new IllegalStateException("No se puede cancelar una cita completada.");
        }

        cita.setEstado(Cita.EstadoCita.CANCELADA);
        cita.setMotivoCancelacion(motivo);
        cita = citaRepository.save(cita);
        log.info("Cita {} cancelada por usuario {}", citaId, solicitanteId);
        return toCitaResumen(cita);
    }

    // ====================================================
    // F-11: Reagendar cita
    // ====================================================
    @Transactional
    public CitaResumenDto reagendarCita(Long citaId, Long pacienteId,
                                         String nuevaFecha, String nuevaHora) {
        Cita cita = citaRepository.findById(citaId)
                .orElseThrow(() -> new IllegalArgumentException("Cita no encontrada"));

        if (!cita.getPaciente().getId().equals(pacienteId)) {
            throw new SecurityException("Solo el paciente puede reagendar su cita.");
        }
        if (cita.getEstado() == Cita.EstadoCita.CANCELADA || cita.getEstado() == Cita.EstadoCita.COMPLETADA) {
            throw new IllegalStateException("No se puede reagendar esta cita en su estado actual.");
        }

        LocalDate fecha = LocalDate.parse(nuevaFecha, FMT_DATE);
        LocalTime hora  = LocalTime.parse(nuevaHora, FMT_TIME);

        if (fecha.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("No se puede reagendar a una fecha pasada.");
        }
        if (citaRepository.existeSlotOcupado(cita.getMedico().getId(), fecha, hora)) {
            throw new IllegalArgumentException("El nuevo horario ya está ocupado.");
        }

        PerfilMedico perfil = perfilMedicoRepository.findByUsuarioId(cita.getMedico().getId()).orElse(null);
        int duracion = perfil != null ? perfil.getDuracionCitaMin() : 30;

        cita.setFechaCita(fecha);
        cita.setHoraInicio(hora);
        cita.setHoraFin(hora.plusMinutes(duracion));
        cita.setEstado(Cita.EstadoCita.CONFIRMADA);
        return toCitaResumen(citaRepository.save(cita));
    }

    // ====================================================
    // F-12: Agenda semanal del médico
    // ====================================================
    public AgendaSemanaDto agendaSemanal(Long medicoId, String fechaInicioStr) {
        LocalDate inicio = LocalDate.parse(fechaInicioStr, FMT_DATE);
        LocalDate fin    = inicio.plusDays(6);

        List<Cita> citas = citaRepository
                .findByMedicoIdAndFechaCitaBetweenOrderByFechaCitaAscHoraInicioAsc(medicoId, inicio, fin);

        AgendaSemanaDto agenda = new AgendaSemanaDto();
        agenda.setFechaInicio(inicio.format(FMT_DATE));
        agenda.setFechaFin(fin.format(FMT_DATE));
        agenda.setCitas(citas.stream().map(this::toCitaResumen).toList());
        agenda.setTotalCitas(citas.size());
        agenda.setCitasPendientes((int) citas.stream().filter(c ->
                c.getEstado() == Cita.EstadoCita.PENDIENTE || c.getEstado() == Cita.EstadoCita.CONFIRMADA).count());
        agenda.setCitasCompletadas((int) citas.stream().filter(c ->
                c.getEstado() == Cita.EstadoCita.COMPLETADA).count());
        agenda.setCitasCanceladas((int) citas.stream().filter(c ->
                c.getEstado() == Cita.EstadoCita.CANCELADA).count());
        return agenda;
    }

    // ====================================================
    // F-13: Detalle de cita
    // ====================================================
    public CitaResumenDto detalleCita(Long citaId, Long solicitanteId) {
        Cita cita = citaRepository.findById(citaId)
                .orElseThrow(() -> new IllegalArgumentException("Cita no encontrada"));

        Usuario solicitante = usuarioRepository.findById(solicitanteId).orElseThrow();
        boolean autorizado = cita.getPaciente().getId().equals(solicitanteId)
                || cita.getMedico().getId().equals(solicitanteId)
                || solicitante.getRol() == Role.ADMINISTRATIVO
                || solicitante.getRol() == Role.ADMINISTRADOR;

        if (!autorizado) throw new SecurityException("No tienes permiso para ver esta cita.");
        return toCitaResumen(cita);
    }

    // ====================================================
    // F-13: Cambiar estado de cita (médico)
    // ====================================================
    @Transactional
    public CitaResumenDto cambiarEstadoCita(Long citaId, Long medicoId, String nuevoEstado) {
        Cita cita = citaRepository.findById(citaId)
                .orElseThrow(() -> new IllegalArgumentException("Cita no encontrada"));

        if (!cita.getMedico().getId().equals(medicoId)) {
            throw new SecurityException("Solo el médico asignado puede cambiar el estado.");
        }

        cita.setEstado(Cita.EstadoCita.valueOf(nuevoEstado.toUpperCase()));
        return toCitaResumen(citaRepository.save(cita));
    }

    // ====================================================
    // F-15: Configurar disponibilidad médica
    // ====================================================
    @Transactional
    public List<DisponibilidadDto> guardarDisponibilidad(Long medicoId,
                                                          List<ConfigDisponibilidadRequest> configs) {
        Usuario medico = usuarioRepository.findById(medicoId)
                .orElseThrow(() -> new IllegalArgumentException("Médico no encontrado"));

        configs.forEach(cfg -> {
            DayOfWeek dia = DayOfWeek.valueOf(cfg.getDiaSemana().toUpperCase());
            // Eliminar registros anteriores para ese día y recrear
            disponibilidadRepository.deleteByMedicoIdAndDiaSemana(medicoId, dia);

            if (cfg.isActivo()) {
                DisponibilidadMedica disp = new DisponibilidadMedica();
                disp.setMedico(medico);
                disp.setDiaSemana(dia);
                disp.setHoraInicio(LocalTime.parse(cfg.getHoraInicio(), FMT_TIME));
                disp.setHoraFin(LocalTime.parse(cfg.getHoraFin(), FMT_TIME));
                disp.setActivo(true);
                disponibilidadRepository.save(disp);
            }
        });

        return obtenerDisponibilidad(medicoId);
    }

    public List<DisponibilidadDto> obtenerDisponibilidad(Long medicoId) {
        return disponibilidadRepository.findByMedicoIdOrderByDiaSemanaAscHoraInicioAsc(medicoId)
                .stream().map(d -> new DisponibilidadDto(
                        d.getDiaSemana().name(),
                        d.getHoraInicio().format(FMT_TIME),
                        d.getHoraFin().format(FMT_TIME),
                        d.isActivo()
                )).toList();
    }

    // ====================================================
    // Helper: Cita → DTO resumen
    // ====================================================
    private CitaResumenDto toCitaResumen(Cita c) {
        CitaResumenDto dto = new CitaResumenDto();
        dto.setId(c.getId());
        dto.setCodigoConfirmacion(c.getCodigoConfirmacion());
        dto.setFechaCita(c.getFechaCita().format(FMT_DATE));
        dto.setHoraInicio(c.getHoraInicio().format(FMT_TIME));
        dto.setHoraFin(c.getHoraFin() != null ? c.getHoraFin().format(FMT_TIME) : "");
        dto.setModalidad(c.getModalidad().name());
        dto.setEstado(c.getEstado().name());
        dto.setPrioridad(c.getPrioridad().name());
        dto.setMotivoConsulta(c.getMotivoConsulta());
        dto.setNombreMedico(c.getMedico().getNombreCompleto());
        dto.setNombrePaciente(c.getPaciente().getNombreCompleto());
        dto.setFechaCreacion(c.getFechaCreacion() != null
                ? c.getFechaCreacion().format(FMT_DATETIME) : "");
        // Agregar especialidad del médico si disponible
        perfilMedicoRepository.findByUsuarioId(c.getMedico().getId())
                .ifPresent(pm -> dto.setEspecialidadMedico(pm.getEspecialidad().getNombre()));
        return dto;
    }
}
