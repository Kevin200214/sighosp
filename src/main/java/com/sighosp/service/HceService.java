package com.sighosp.service;

import com.sighosp.dto.HceDtos.*;
import com.sighosp.entity.*;
import com.sighosp.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Servicio HCE y Prescripción – SIGHOSP Sprint 3.
 *
 * F-16: Abrir HCE del paciente
 * F-17: Registrar nueva consulta
 * F-18: Buscador CIE-10
 * F-19: Signos vitales con semáforo
 * F-20: Emitir prescripción médica
 * F-21: Ver prescripción
 * F-22: HCE resumida para el paciente
 * F-23: Panel de alertas clínicas
 */
@Service
public class HceService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter FMT_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final HistoriaClinicaRepository hceRepository;
    private final SignosVitalesRepository signosRepository;
    private final PrescripcionRepository prescripcionRepository;
    private final UsuarioRepository usuarioRepository;
    private final CitaRepository citaRepository;
    private final PerfilMedicoRepository perfilMedicoRepository;

    public HceService(HistoriaClinicaRepository hceRepository,
                      SignosVitalesRepository signosRepository,
                      PrescripcionRepository prescripcionRepository,
                      UsuarioRepository usuarioRepository,
                      CitaRepository citaRepository,
                      PerfilMedicoRepository perfilMedicoRepository) {
        this.hceRepository = hceRepository;
        this.signosRepository = signosRepository;
        this.prescripcionRepository = prescripcionRepository;
        this.usuarioRepository = usuarioRepository;
        this.citaRepository = citaRepository;
        this.perfilMedicoRepository = perfilMedicoRepository;
    }

    // ====================================================
    // F-16: Abrir HCE completa del paciente (vista médico)
    // ====================================================
    public List<EpisodioDto> obtenerHcePaciente(Long pacienteId, Long medicoId) {
        verificarAccesoHce(pacienteId, medicoId);
        List<HistoriaClinica> episodios =
                hceRepository.findByPacienteIdOrderByFechaConsultaDesc(pacienteId);
        return episodios.stream().map(this::toEpisodioDto).toList();
    }

    public EpisodioDto obtenerEpisodio(Long episodioId, Long solicitanteId) {
        HistoriaClinica hce = hceRepository.findById(episodioId)
                .orElseThrow(() -> new IllegalArgumentException("Episodio no encontrado"));
        boolean autorizado = hce.getMedico().getId().equals(solicitanteId)
                || hce.getPaciente().getId().equals(solicitanteId);
        if (!autorizado) throw new SecurityException("No tienes acceso a este episodio.");
        return toEpisodioDto(hce);
    }

    // ====================================================
    // F-17: Registrar nueva consulta
    // ====================================================
    @Transactional
    public EpisodioDto registrarConsulta(Long medicoId, NuevaConsultaRequest req) {
        Usuario medico = usuarioRepository.findById(medicoId)
                .orElseThrow(() -> new IllegalArgumentException("Médico no encontrado"));
        Usuario paciente = usuarioRepository.findById(req.getPacienteId())
                .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado"));

        HistoriaClinica hce = new HistoriaClinica();
        hce.setMedico(medico);
        hce.setPaciente(paciente);
        hce.setMotivoConsulta(req.getMotivoConsulta());
        hce.setAnamnesis(req.getAnamnesis());
        hce.setExamenFisico(req.getExamenFisico());
        hce.setPlanTratamiento(req.getPlanTratamiento());
        hce.setObservaciones(req.getObservaciones());
        hce.setCie10Codigo(req.getCie10Codigo());
        hce.setCie10Descripcion(req.getCie10Descripcion());
        hce.setTipoDiagnostico(req.getTipoDiagnostico() != null ? req.getTipoDiagnostico() : "PRINCIPAL");

        if (req.getCitaId() != null) {
            citaRepository.findById(req.getCitaId()).ifPresent(cita -> {
                hce.setCita(cita);
                // Actualizar estado de la cita a COMPLETADA
                cita.setEstado(Cita.EstadoCita.COMPLETADA);
                citaRepository.save(cita);
            });
        }

        return toEpisodioDto(hceRepository.save(hce));
    }

    // ====================================================
    // F-18: Buscador CIE-10
    // ====================================================
    public List<Cie10Dto> buscarCie10(String query) {
        if (query == null || query.trim().length() < 2) return Collections.emptyList();
        String q = query.trim().toLowerCase();
        return CIE10_CATALOGO.stream()
                .filter(c -> c.getCodigo().toLowerCase().contains(q)
                          || c.getDescripcion().toLowerCase().contains(q))
                .limit(20)
                .toList();
    }

    // ====================================================
    // F-19: Registrar signos vitales
    // ====================================================
    @Transactional
    public SignosVitalesDto registrarSignosVitales(Long registradoPorId, SignosVitalesRequest req) {
        HistoriaClinica hce = hceRepository.findById(req.getHistoriaClinicaId())
                .orElseThrow(() -> new IllegalArgumentException("Episodio HCE no encontrado"));

        Usuario registradoPor = usuarioRepository.findById(registradoPorId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        SignosVitales sv = new SignosVitales();
        sv.setHistoriaClinica(hce);
        sv.setRegistradoPor(registradoPor);
        sv.setTemperatura(req.getTemperatura());
        sv.setPresionSistolica(req.getPresionSistolica());
        sv.setPresionDiastolica(req.getPresionDiastolica());
        sv.setFrecuenciaCardiaca(req.getFrecuenciaCardiaca());
        sv.setSaturacionOxigeno(req.getSaturacionOxigeno());
        sv.setFrecuenciaRespiratoria(req.getFrecuenciaRespiratoria());
        sv.setPesoKg(req.getPesoKg());
        sv.setTallaCm(req.getTallaCm());
        sv.setGlucemia(req.getGlucemia());
        sv.calcularEstado();

        return toSignosVitalesDto(signosRepository.save(sv));
    }

    // ====================================================
    // F-20: Emitir prescripción médica
    // ====================================================
    @Transactional
    public PrescripcionDto emitirPrescripcion(Long medicoId, PrescripcionRequest req) {
        HistoriaClinica hce = hceRepository.findById(req.getHistoriaClinicaId())
                .orElseThrow(() -> new IllegalArgumentException("Episodio HCE no encontrado"));
        Usuario medico = usuarioRepository.findById(medicoId)
                .orElseThrow(() -> new IllegalArgumentException("Médico no encontrado"));
        Usuario paciente = usuarioRepository.findById(req.getPacienteId())
                .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado"));

        Prescripcion presc = new Prescripcion();
        presc.setHistoriaClinica(hce);
        presc.setMedico(medico);
        presc.setPaciente(paciente);
        presc.setDiagnosticoReferencia(req.getDiagnosticoReferencia());
        presc.setObservacionesGenerales(req.getObservacionesGenerales());

        List<LineaMedicamento> lineas = req.getMedicamentos().stream().map(r -> {
            LineaMedicamento lm = new LineaMedicamento();
            lm.setPrescripcion(presc);
            lm.setNombreMedicamento(r.getNombreMedicamento());
            lm.setConcentracion(r.getConcentracion());
            lm.setFormaFarmaceutica(r.getFormaFarmaceutica());
            lm.setDosis(r.getDosis());
            lm.setViaAdministracion(r.getViaAdministracion());
            lm.setFrecuencia(r.getFrecuencia());
            lm.setDuracion(r.getDuracion());
            lm.setIndicacionesEspeciales(r.getIndicacionesEspeciales());
            lm.setCantidadDispensar(r.getCantidadDispensar());
            return lm;
        }).collect(Collectors.toList());

        presc.setMedicamentos(lineas);
        return toPrescripcionDto(prescripcionRepository.save(presc));
    }

    // ====================================================
    // F-21: Obtener prescripción por ID o código
    // ====================================================
    public PrescripcionDto obtenerPrescripcion(Long id, Long solicitanteId) {
        Prescripcion p = prescripcionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Prescripción no encontrada"));
        boolean autorizado = p.getMedico().getId().equals(solicitanteId)
                || p.getPaciente().getId().equals(solicitanteId);
        if (!autorizado) throw new SecurityException("No tienes acceso a esta prescripción.");
        return toPrescripcionDto(p);
    }

    public List<PrescripcionDto> listarPrescripcionesPaciente(Long pacienteId) {
        return prescripcionRepository.findByPacienteIdOrderByFechaEmisionDesc(pacienteId)
                .stream().map(this::toPrescripcionDto).toList();
    }

    // ====================================================
    // F-22: HCE resumida para el paciente (solo lectura)
    // ====================================================
    public HceResumidaDto obtenerHceResumida(Long pacienteId) {
        Usuario paciente = usuarioRepository.findById(pacienteId)
                .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado"));

        List<HistoriaClinica> consultas = hceRepository.findByPacienteIdOrderByFechaConsultaDesc(pacienteId);

        // Diagnósticos únicos activos (de las últimas 10 consultas)
        List<String> diagnosticos = consultas.stream()
                .filter(h -> h.getCie10Codigo() != null)
                .map(h -> h.getCie10Codigo() + " – " + h.getCie10Descripcion())
                .distinct().limit(5).toList();

        // Medicamentos activos de prescripciones activas
        List<String> medicamentos = prescripcionRepository
                .findByPacienteIdAndEstadoOrderByFechaEmisionDesc(pacienteId, Prescripcion.EstadoPrescripcion.ACTIVA)
                .stream()
                .flatMap(p -> p.getMedicamentos().stream())
                .map(lm -> lm.getNombreMedicamento() + " " + (lm.getConcentracion() != null ? lm.getConcentracion() : ""))
                .distinct().limit(8).toList();

        // Alertas (F-23)
        List<AlertaClinicaDto> alertas = generarAlertas(consultas);

        HceResumidaDto dto = new HceResumidaDto();
        dto.setNombrePaciente(paciente.getNombreCompleto());
        dto.setTipoDocumento(paciente.getTipoDocumento().name());
        dto.setNumeroDocumento(paciente.getNumeroDocumento());
        dto.setUltimasConsultas(consultas.stream().limit(5).map(this::toEpisodioResumido).toList());
        dto.setDiagnosticosActivos(diagnosticos);
        dto.setMedicamentosActivos(medicamentos);
        dto.setAlertas(alertas);
        dto.setTotalConsultas(consultas.size());
        return dto;
    }

    // ====================================================
    // F-23: Panel de alertas clínicas
    // ====================================================
    public List<AlertaClinicaDto> obtenerAlertas(Long pacienteId) {
        List<HistoriaClinica> consultas = hceRepository.findByPacienteIdOrderByFechaConsultaDesc(pacienteId);
        return generarAlertas(consultas);
    }

    private List<AlertaClinicaDto> generarAlertas(List<HistoriaClinica> consultas) {
        List<AlertaClinicaDto> alertas = new ArrayList<>();

        // Alertas por signos vitales críticos recientes
        consultas.stream().limit(3).forEach(hce -> {
            signosRepository.findFirstByHistoriaClinicaIdOrderByFechaRegistroDesc(hce.getId())
                    .ifPresent(sv -> {
                        if (sv.getEstadoGeneral() == SignosVitales.EstadoSignos.CRITICO) {
                            alertas.add(new AlertaClinicaDto("SIGNO_VITAL_CRITICO",
                                    "Signos vitales críticos registrados en la última consulta",
                                    "ALTA", hce.getFechaConsulta().format(FMT_DATE)));
                        } else if (sv.getEstadoGeneral() == SignosVitales.EstadoSignos.ALERTA) {
                            alertas.add(new AlertaClinicaDto("SIGNO_VITAL_ALERTA",
                                    "Signos vitales fuera de rango normal",
                                    "MEDIA", hce.getFechaConsulta().format(FMT_DATE)));
                        }
                    });
        });

        // Alertas por diagnósticos de riesgo (diabetes, HTA)
        consultas.stream()
                .filter(h -> h.getCie10Codigo() != null)
                .forEach(hce -> {
                    String cod = hce.getCie10Codigo().toUpperCase();
                    if (cod.startsWith("E11") || cod.startsWith("E10")) {
                        alertas.add(new AlertaClinicaDto("CONDICION_CRONICA",
                                "Paciente con diagnóstico de Diabetes Mellitus – control glucémico requerido",
                                "MEDIA", hce.getFechaConsulta().format(FMT_DATE)));
                    }
                    if (cod.startsWith("I10") || cod.startsWith("I11")) {
                        alertas.add(new AlertaClinicaDto("CONDICION_CRONICA",
                                "Paciente con diagnóstico de Hipertensión Arterial – monitoreo de PA requerido",
                                "MEDIA", hce.getFechaConsulta().format(FMT_DATE)));
                    }
                });

        return alertas.stream().distinct().limit(5).toList();
    }

    // ====================================================
    // Helpers: Entity → DTO
    // ====================================================
    private EpisodioDto toEpisodioDto(HistoriaClinica h) {
        EpisodioDto dto = new EpisodioDto();
        dto.setId(h.getId());
        dto.setFechaConsulta(h.getFechaConsulta() != null ? h.getFechaConsulta().format(FMT) : "");
        dto.setNombreMedico(h.getMedico().getNombreCompleto());
        dto.setMotivoConsulta(h.getMotivoConsulta());
        dto.setCie10Codigo(h.getCie10Codigo());
        dto.setCie10Descripcion(h.getCie10Descripcion());
        dto.setTipoDiagnostico(h.getTipoDiagnostico());
        dto.setEstado(h.getEstado().name());
        dto.setAnamnesis(h.getAnamnesis());
        dto.setExamenFisico(h.getExamenFisico());
        dto.setPlanTratamiento(h.getPlanTratamiento());
        dto.setObservaciones(h.getObservaciones());

        // Especialidad del médico
        perfilMedicoRepository.findByUsuarioId(h.getMedico().getId())
                .ifPresent(pm -> dto.setEspecialidadMedico(pm.getEspecialidad().getNombre()));

        // Últimos signos vitales
        signosRepository.findFirstByHistoriaClinicaIdOrderByFechaRegistroDesc(h.getId())
                .ifPresent(sv -> dto.setUltimosSignosVitales(toSignosVitalesDto(sv)));

        // Prescripciones del episodio
        dto.setPrescripciones(prescripcionRepository.findByHistoriaClinicaId(h.getId())
                .stream().map(this::toPrescripcionDto).toList());
        return dto;
    }

    private EpisodioDto toEpisodioResumido(HistoriaClinica h) {
        EpisodioDto dto = new EpisodioDto();
        dto.setId(h.getId());
        dto.setFechaConsulta(h.getFechaConsulta() != null ? h.getFechaConsulta().format(FMT) : "");
        dto.setNombreMedico(h.getMedico().getNombreCompleto());
        dto.setMotivoConsulta(h.getMotivoConsulta());
        dto.setCie10Codigo(h.getCie10Codigo());
        dto.setCie10Descripcion(h.getCie10Descripcion());
        dto.setEstado(h.getEstado().name());
        perfilMedicoRepository.findByUsuarioId(h.getMedico().getId())
                .ifPresent(pm -> dto.setEspecialidadMedico(pm.getEspecialidad().getNombre()));
        return dto;
    }

    private SignosVitalesDto toSignosVitalesDto(SignosVitales sv) {
        SignosVitalesDto dto = new SignosVitalesDto();
        dto.setId(sv.getId());
        dto.setFechaRegistro(sv.getFechaRegistro() != null ? sv.getFechaRegistro().format(FMT) : "");
        if (sv.getRegistradoPor() != null) dto.setRegistradoPor(sv.getRegistradoPor().getNombreCompleto());
        dto.setTemperatura(sv.getTemperatura());
        dto.setPresionSistolica(sv.getPresionSistolica());
        dto.setPresionDiastolica(sv.getPresionDiastolica());
        dto.setFrecuenciaCardiaca(sv.getFrecuenciaCardiaca());
        dto.setSaturacionOxigeno(sv.getSaturacionOxigeno());
        dto.setFrecuenciaRespiratoria(sv.getFrecuenciaRespiratoria());
        dto.setPesoKg(sv.getPesoKg());
        dto.setTallaCm(sv.getTallaCm());
        dto.setGlucemia(sv.getGlucemia());
        dto.setEstadoGeneral(sv.getEstadoGeneral().name());
        // Semáforos individuales
        dto.setEstadoTemperatura(sv.getTemperatura() != null
            ? (sv.getTemperatura() < 35 || sv.getTemperatura() > 40 ? "CRITICO"
             : sv.getTemperatura() < 36 || sv.getTemperatura() > 37.5 ? "ALERTA" : "NORMAL") : null);
        dto.setEstadoPresion(sv.getPresionSistolica() != null
            ? (sv.getPresionSistolica() < 80 || sv.getPresionSistolica() > 180 ? "CRITICO"
             : sv.getPresionSistolica() < 90 || sv.getPresionSistolica() > 140 ? "ALERTA" : "NORMAL") : null);
        dto.setEstadoFrecuenciaCardiaca(sv.getFrecuenciaCardiaca() != null
            ? (sv.getFrecuenciaCardiaca() < 40 || sv.getFrecuenciaCardiaca() > 150 ? "CRITICO"
             : sv.getFrecuenciaCardiaca() < 60 || sv.getFrecuenciaCardiaca() > 100 ? "ALERTA" : "NORMAL") : null);
        dto.setEstadoSaturacion(sv.getSaturacionOxigeno() != null
            ? (sv.getSaturacionOxigeno() < 90 ? "CRITICO"
             : sv.getSaturacionOxigeno() < 95 ? "ALERTA" : "NORMAL") : null);
        dto.setEstadoGlucemia(sv.getGlucemia() != null
            ? (sv.getGlucemia() < 50 || sv.getGlucemia() > 400 ? "CRITICO"
             : sv.getGlucemia() < 70 || sv.getGlucemia() > 180 ? "ALERTA" : "NORMAL") : null);
        return dto;
    }

    private PrescripcionDto toPrescripcionDto(Prescripcion p) {
        PrescripcionDto dto = new PrescripcionDto();
        dto.setId(p.getId());
        dto.setCodigoPrescripcion(p.getCodigoPrescripcion());
        dto.setFechaEmision(p.getFechaEmision() != null ? p.getFechaEmision().format(FMT) : "");
        dto.setNombreMedico(p.getMedico().getNombreCompleto());
        dto.setNombrePaciente(p.getPaciente().getNombreCompleto());
        dto.setDiagnosticoReferencia(p.getDiagnosticoReferencia());
        dto.setEstado(p.getEstado().name());
        dto.setObservacionesGenerales(p.getObservacionesGenerales());
        dto.setMedicamentos(p.getMedicamentos().stream().map(lm -> {
            LineaMedicamentoDto ldto = new LineaMedicamentoDto();
            ldto.setId(lm.getId());
            ldto.setNombreMedicamento(lm.getNombreMedicamento());
            ldto.setConcentracion(lm.getConcentracion());
            ldto.setFormaFarmaceutica(lm.getFormaFarmaceutica());
            ldto.setDosis(lm.getDosis());
            ldto.setViaAdministracion(lm.getViaAdministracion());
            ldto.setFrecuencia(lm.getFrecuencia());
            ldto.setDuracion(lm.getDuracion());
            ldto.setIndicacionesEspeciales(lm.getIndicacionesEspeciales());
            ldto.setCantidadDispensar(lm.getCantidadDispensar());
            return ldto;
        }).toList());
        return dto;
    }

    private void verificarAccesoHce(Long pacienteId, Long medicoId) {
        Usuario medico = usuarioRepository.findById(medicoId)
                .orElseThrow(() -> new IllegalArgumentException("Médico no encontrado"));
        boolean puedeAcceder = medico.getRol() == Role.MEDICO
                || medico.getRol() == Role.ENFERMERO
                || medico.getRol() == Role.ADMINISTRADOR
                || medico.getRol() == Role.AUDITOR_MEDICO;
        if (!puedeAcceder) throw new SecurityException("No tienes permiso para acceder a la HCE.");
    }

    // ====================================================
    // F-18: Catálogo CIE-10 (50+ códigos frecuentes)
    // ====================================================
    private static final List<Cie10Dto> CIE10_CATALOGO = List.of(
        new Cie10Dto("J00","Rinofaringitis aguda (resfriado común)","Respiratorio"),
        new Cie10Dto("J06.9","Infección aguda de las vías respiratorias superiores, no especificada","Respiratorio"),
        new Cie10Dto("J18.9","Neumonía, no especificada","Respiratorio"),
        new Cie10Dto("J20.9","Bronquitis aguda, no especificada","Respiratorio"),
        new Cie10Dto("J45.9","Asma, no especificada","Respiratorio"),
        new Cie10Dto("J11.1","Influenza con otras manifestaciones respiratorias","Respiratorio"),
        new Cie10Dto("I10","Hipertensión esencial (primaria)","Cardiovascular"),
        new Cie10Dto("I11.9","Cardiopatía hipertensiva sin insuficiencia cardiaca","Cardiovascular"),
        new Cie10Dto("I20.9","Angina de pecho, no especificada","Cardiovascular"),
        new Cie10Dto("I21.9","Infarto agudo del miocardio, no especificado","Cardiovascular"),
        new Cie10Dto("I25.1","Enfermedad aterosclerótica del corazón","Cardiovascular"),
        new Cie10Dto("I50.9","Insuficiencia cardiaca, no especificada","Cardiovascular"),
        new Cie10Dto("E11.9","Diabetes mellitus tipo 2 sin complicaciones","Endocrino"),
        new Cie10Dto("E10.9","Diabetes mellitus tipo 1 sin complicaciones","Endocrino"),
        new Cie10Dto("E11.40","Diabetes mellitus tipo 2 con neuropatía diabética no especificada","Endocrino"),
        new Cie10Dto("E03.9","Hipotiroidismo, no especificado","Endocrino"),
        new Cie10Dto("E05.9","Tirotoxicosis, no especificada","Endocrino"),
        new Cie10Dto("E66.9","Obesidad, no especificada","Endocrino"),
        new Cie10Dto("K29.7","Gastritis, no especificada","Digestivo"),
        new Cie10Dto("K21.0","Enfermedad por reflujo gastroesofágico con esofagitis","Digestivo"),
        new Cie10Dto("K57.30","Diverticulosis del intestino grueso sin perforación ni absceso","Digestivo"),
        new Cie10Dto("K80.20","Cálculo de la vesícula biliar sin colecistitis","Digestivo"),
        new Cie10Dto("K59.00","Estreñimiento, no especificado","Digestivo"),
        new Cie10Dto("K92.1","Melena","Digestivo"),
        new Cie10Dto("N39.0","Infección de vías urinarias, sitio no especificado","Urológico"),
        new Cie10Dto("N18.9","Enfermedad renal crónica, no especificada","Urológico"),
        new Cie10Dto("N20.0","Cálculo del riñón","Urológico"),
        new Cie10Dto("N40","Hiperplasia de la próstata","Urológico"),
        new Cie10Dto("M54.5","Lumbago no especificado","Músculo-esquelético"),
        new Cie10Dto("M54.4","Lumbago con ciática","Músculo-esquelético"),
        new Cie10Dto("M10.9","Gota, no especificada","Músculo-esquelético"),
        new Cie10Dto("M05.9","Artritis reumatoide seropositiva, no especificada","Músculo-esquelético"),
        new Cie10Dto("M17.9","Gonartrosis, no especificada","Músculo-esquelético"),
        new Cie10Dto("G43.9","Migraña, no especificada","Neurológico"),
        new Cie10Dto("G40.9","Epilepsia, tipo no especificado","Neurológico"),
        new Cie10Dto("G35","Esclerosis múltiple","Neurológico"),
        new Cie10Dto("R51","Cefalea","Neurológico"),
        new Cie10Dto("R10.4","Otros dolores abdominales y los no especificados","General"),
        new Cie10Dto("R50.9","Fiebre, no especificada","General"),
        new Cie10Dto("R05","Tos","General"),
        new Cie10Dto("R06.0","Disnea","General"),
        new Cie10Dto("R07.4","Dolor torácico, no especificado","General"),
        new Cie10Dto("R11","Náusea y vómitos","General"),
        new Cie10Dto("F32.9","Episodio depresivo, no especificado","Mental"),
        new Cie10Dto("F41.1","Trastorno de ansiedad generalizada","Mental"),
        new Cie10Dto("F10.1","Trastornos mentales y del comportamiento debidos al uso de alcohol","Mental"),
        new Cie10Dto("Z00.0","Examen médico general","Preventivo"),
        new Cie10Dto("Z30.0","Consejo y asesoramiento general sobre anticoncepción","Preventivo"),
        new Cie10Dto("Z34.9","Supervisión de embarazo normal, no especificado","Obstétrico"),
        new Cie10Dto("O80","Parto único espontáneo","Obstétrico"),
        new Cie10Dto("A09","Otras gastroenteritis y colitis de origen infeccioso","Infeccioso"),
        new Cie10Dto("A15.0","Tuberculosis del pulmón, confirmada por hallazgo microscópico","Infeccioso"),
        new Cie10Dto("B00.9","Infección debida a herpesvirus, no especificada","Infeccioso"),
        new Cie10Dto("L20.9","Dermatitis atópica, no especificada","Dermatológico"),
        new Cie10Dto("L40.0","Psoriasis vulgar","Dermatológico"),
        new Cie10Dto("H10.9","Conjuntivitis, no especificada","Oftalmológico"),
        new Cie10Dto("H52.4","Presbicia","Oftalmológico")
    );
}
