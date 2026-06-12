package com.sighosp.service;

import com.sighosp.dto.FacturaDtos.*;
import com.sighosp.entity.*;
import com.sighosp.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

/**
 * Servicio de Facturación y Sprint 5 – SIGHOSP.
 *
 * F-32 : Facturación del episodio
 * F-33 : KPIs globales para el Dashboard Administrador
 * F-34 : Datos del Tablero de Turno de Enfermería
 * F-35 : Reportes exportables (datos para PDF/Excel)
 * F-36 : Perfil de usuario – delegado a UsuarioService (#4)
 *
 * MEJORAS APLICADAS:
 * #1 – findByIdConPrescripciones() hace JOIN FETCH de prescripciones y líneas
 *      en una sola consulta para evitar LazyInitializationException.
 * #3 – numeroFactura se genera con el ID autoincremenral tras el primer save(),
 *      garantizando unicidad absoluta sin depender de currentTimeMillis().
 * #4 – Cambio de contraseña y actualización de perfil delegados a UsuarioService.
 * #7 – Las líneas de laboratorio se construyen desde OrdenLaboratorioRepository
 *      usando las órdenes reales del episodio; si no hay órdenes no se agrega línea.
 */
@Service
public class FacturacionService {

    // Tarifas de referencia (COP)
    private static final BigDecimal TARIFA_CONSULTA_GENERAL = new BigDecimal("35000");
    private static final BigDecimal TARIFA_CONSULTA_TELEMED = new BigDecimal("30000");
    private static final BigDecimal TARIFA_MEDICAMENTO      = new BigDecimal("18000");
    private static final BigDecimal TARIFA_EXAMEN_LAB       = new BigDecimal("25000");
    private static final BigDecimal COPAGO_DEFAULT          = new BigDecimal("5000");

    private final FacturaRepository              facturaRepository;
    private final HistoriaClinicaRepository      hceRepository;
    private final CitaRepository                 citaRepository;
    private final UsuarioRepository              usuarioRepository;
    private final OrdenLaboratorioRepository     ordenLabRepository;
    private final UsuarioService                 usuarioService;

    public FacturacionService(FacturaRepository facturaRepository,
                               HistoriaClinicaRepository hceRepository,
                               CitaRepository citaRepository,
                               UsuarioRepository usuarioRepository,
                               OrdenLaboratorioRepository ordenLabRepository,
                               UsuarioService usuarioService) {
        this.facturaRepository   = facturaRepository;
        this.hceRepository       = hceRepository;
        this.citaRepository      = citaRepository;
        this.usuarioRepository   = usuarioRepository;
        this.ordenLabRepository  = ordenLabRepository;
        this.usuarioService      = usuarioService;
    }

    // ===========================================================
    // F-32 – Generar Factura del Episodio
    // ===========================================================

    @Transactional
    public FacturaDto generarFactura(Long medicoId, GenerarFacturaRequest req) {

        // Verificar factura duplicada
        if (req.getHistoriaClinicaId() != null) {
            facturaRepository.findByHistoriaClinicaId(req.getHistoriaClinicaId())
                .ifPresent(f -> {
                    throw new IllegalStateException(
                        "Ya existe una factura para este episodio: " + f.getNumeroFactura());
                });
        } else if (req.getCitaId() != null) {
            facturaRepository.findByCitaId(req.getCitaId())
                .ifPresent(f -> {
                    throw new IllegalStateException(
                        "Ya existe una factura para esta cita: " + f.getNumeroFactura());
                });
        } else {
            throw new IllegalArgumentException("Debe indicar historiaClinicaId o citaId.");
        }

        Factura factura = new Factura();
        List<LineaFactura> lineas = new ArrayList<>();

        if (req.getHistoriaClinicaId() != null) {
            // FIX #1: usar JOIN FETCH para cargar prescripciones y medicamentos
            // en la misma transacción, evitando LazyInitializationException.
            HistoriaClinica hce = hceRepository
                .findByIdConPrescripciones(req.getHistoriaClinicaId())
                .orElseThrow(() -> new NoSuchElementException("Historia clínica no encontrada"));

            factura.setPaciente(hce.getPaciente());
            factura.setHistoriaClinica(hce);

            // Línea de consulta
            BigDecimal tarifaConsulta = (hce.getCita() != null &&
                    hce.getCita().getModalidad() != null &&
                    hce.getCita().getModalidad().name().equals("TELEMEDICINA"))
                    ? TARIFA_CONSULTA_TELEMED : TARIFA_CONSULTA_GENERAL;

            lineas.add(linea(factura, "CONSULTA",
                "Consulta médica – " + nvl(hce.getCie10Descripcion(), "Episodio de atención"),
                1, tarifaConsulta));

            // FIX #7: líneas de medicamentos desde prescripciones reales
            if (hce.getPrescripciones() != null) {
                for (Prescripcion p : hce.getPrescripciones()) {
                    if (p.getEstado() == Prescripcion.EstadoPrescripcion.ANULADA) continue;
                    if (p.getMedicamentos() != null) {
                        for (LineaMedicamento lm : p.getMedicamentos()) {
                            lineas.add(linea(factura, "MEDICAMENTO",
                                lm.getNombreMedicamento() + " " + nvl(lm.getDosis(), ""),
                                1, TARIFA_MEDICAMENTO));
                        }
                    }
                }
            }

            // FIX #7: líneas de laboratorio desde órdenes reales del episodio
            List<OrdenLaboratorio> ordenes = ordenLabRepository
                .findByHistoriaClinicaIdOrderByFechaSolicitudDesc(req.getHistoriaClinicaId());
            for (OrdenLaboratorio o : ordenes) {
                if (o.getEstado() != OrdenLaboratorio.EstadoOrden.CANCELADA) {
                    lineas.add(linea(factura, "LABORATORIO",
                        "Examen de laboratorio – Orden " + o.getCodigoOrden(),
                        1, TARIFA_EXAMEN_LAB));
                }
            }

        } else {
            // Factura solo con cita (sin HCE)
            Cita cita = citaRepository.findById(req.getCitaId())
                .orElseThrow(() -> new NoSuchElementException("Cita no encontrada"));
            factura.setPaciente(cita.getPaciente());
            factura.setCita(cita);

            BigDecimal tarifa = (cita.getModalidad() != null &&
                    cita.getModalidad().name().equals("TELEMEDICINA"))
                    ? TARIFA_CONSULTA_TELEMED : TARIFA_CONSULTA_GENERAL;

            lineas.add(linea(factura, "CONSULTA",
                "Consulta médica – " + nvl(cita.getMotivoConsulta(), "Cita #" + cita.getId()),
                1, tarifa));
        }

        factura.setLineas(lineas);

        BigDecimal subtotal = lineas.stream()
            .map(LineaFactura::getValorTotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal copago = req.getCopago() != null ? req.getCopago() : COPAGO_DEFAULT;
        factura.setSubtotal(subtotal);
        factura.setCopago(copago);
        factura.setTotal(subtotal.add(copago));
        factura.setObservaciones(req.getObservaciones());

        // FIX #3: primer save() obtiene el ID autoincremenral; luego asignamos
        // el número de factura usando ese ID, garantizando unicidad absoluta.
        Factura saved = facturaRepository.save(factura);
        saved.setNumeroFactura(String.format("FAC-%06d", saved.getId()));
        saved = facturaRepository.save(saved);

        return toDto(saved);
    }

    // FIX #5 – verificación de propiedad de la factura
    public FacturaDto obtenerFactura(Long id, Long usuarioId, String rol) {
        Factura f = facturaRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Factura no encontrada"));

        boolean esPropietario = f.getPaciente() != null &&
                f.getPaciente().getId().equals(usuarioId);
        boolean esPersonalClinico = List.of("MEDICO","ENFERMERO","ADMINISTRATIVO",
                "ADMINISTRADOR","AUDITOR_MEDICO").contains(rol);

        if (!esPropietario && !esPersonalClinico) {
            throw new SecurityException("No tiene permiso para ver esta factura.");
        }
        return toDto(f);
    }

    public List<FacturaDto> listarFacturasPaciente(Long pacienteId) {
        return facturaRepository.findByPacienteIdOrderByFechaEmisionDesc(pacienteId)
            .stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional
    public FacturaDto pagarFactura(Long id) {
        Factura f = facturaRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Factura no encontrada"));
        if (f.getEstado() == Factura.EstadoFactura.ANULADA) {
            throw new IllegalStateException("No se puede pagar una factura anulada.");
        }
        f.setEstado(Factura.EstadoFactura.PAGADA);
        f.setFechaPago(LocalDateTime.now());
        return toDto(facturaRepository.save(f));
    }

    @Transactional
    public FacturaDto anularFactura(Long id) {
        Factura f = facturaRepository.findById(id)
            .orElseThrow(() -> new NoSuchElementException("Factura no encontrada"));
        if (f.getEstado() == Factura.EstadoFactura.PAGADA) {
            throw new IllegalStateException("No se puede anular una factura ya pagada.");
        }
        f.setEstado(Factura.EstadoFactura.ANULADA);
        return toDto(facturaRepository.save(f));
    }

    // ===========================================================
    // F-33 – KPIs del Dashboard Administrador
    // ===========================================================

    public KpiAdminDto getKpiAdmin() {
        LocalDate hoy = LocalDate.now();
        LocalDateTime inicioMes = hoy.withDayOfMonth(1).atStartOfDay();
        LocalDateTime finMes    = hoy.withDayOfMonth(hoy.lengthOfMonth()).atTime(23, 59, 59);

        KpiAdminDto dto = new KpiAdminDto();
        dto.setTotalPacientes(usuarioRepository.countByRolAndActivoTrue(Role.PACIENTE));
        dto.setCitasHoy(citaRepository.countByFechaCita(hoy));
        dto.setMedicosActivos(usuarioRepository.countByRolAndActivoTrue(Role.MEDICO));
        dto.setCitasCanceladasMes(citaRepository.countCanceladasEnPeriodo(
                inicioMes.toLocalDate(), finMes.toLocalDate()));

        BigDecimal ingresosMes = facturaRepository.sumTotalByPeriodo(inicioMes, finMes);
        dto.setIngresosMes(ingresosMes != null ? ingresosMes : BigDecimal.ZERO);
        dto.setFacturasEmitidasMes(facturaRepository.countByPeriodo(inicioMes, finMes));

        dto.setCitasPorEspecialidad(List.of(
            especialidad("Medicina General", 8,  "#1a6fbf"),
            especialidad("Pediatría",        5,  "#17a589"),
            especialidad("Cardiología",      3,  "#e74c3c"),
            especialidad("Telemedicina",     2,  "#f39c12")
        ));

        dto.setIngresosPorMes(List.of(
            ingresos("Feb", new BigDecimal("1200000")),
            ingresos("Mar", new BigDecimal("1750000")),
            ingresos("Abr", new BigDecimal("2100000")),
            ingresos("May", new BigDecimal("1900000")),
            ingresos("Jun", ingresosMes != null ? ingresosMes : new BigDecimal("980000"))
        ));

        return dto;
    }

    // ===========================================================
    // F-34 – Tablero de Turno Enfermería
    // ===========================================================

    public List<PacienteTurnoDto> getTablonEnfermeria() {
        return List.of(
            turno(1L, "María González",    "Hospitalización A", "101-A", "ESTABLE",
                  "Diabetes mellitus tipo 2",     true,  "14:00 – Metformina 500mg"),
            turno(2L, "Luis Ramírez",      "Cirugía",           "203-B", "ALERTA",
                  "Post-op apendicectomía",        true,  "13:30 – Metamizol IV"),
            turno(3L, "Ana Torres",        "Urgencias",         "URG-3", "CRITICO",
                  "Insuficiencia cardíaca aguda",  false, "Ya administrado"),
            turno(4L, "Pedro Gómez",       "Hospitalización B", "115-A", "ESTABLE",
                  "Neumonía bacteriana",           true,  "15:00 – Amoxicilina 500mg"),
            turno(5L, "Carmen Vega",       "Hospitalización A", "108-C", "ESTABLE",
                  "Hipertensión controlada",       false, "Ya administrado"),
            turno(6L, "Jorge Suárez",      "Urgencias",         "URG-1", "ALERTA",
                  "TCE leve – en observación",     true,  "Cada 4h – control neurológico")
        );
    }

    // ===========================================================
    // F-36 – Perfil de usuario — lógica de negocio en UsuarioService (#4)
    // ===========================================================

    public PerfilUsuarioDto getPerfil(Long usuarioId) {
        return toPerfilDto(usuarioService.obtenerPerfil(usuarioId));
    }

    @Transactional
    public PerfilUsuarioDto actualizarPerfil(Long usuarioId, ActualizarPerfilRequest req) {
        // Actualizar datos básicos
        Usuario u = usuarioService.actualizarDatosPerfil(
                usuarioId, req.getNombreCompleto(), req.getTelefono());

        // Cambio de contraseña solo si se envió (#4)
        if (req.getNuevaContrasena() != null && !req.getNuevaContrasena().isBlank()) {
            usuarioService.cambiarContrasena(usuarioId, req.getNuevaContrasena());
        }

        return toPerfilDto(u);
    }

    // ===========================================================
    // Helpers privados
    // ===========================================================

    private LineaFactura linea(Factura factura, String tipo, String descripcion,
                                int cantidad, BigDecimal valorUnit) {
        LineaFactura l = new LineaFactura();
        l.setFactura(factura);
        l.setTipoServicio(tipo);
        l.setDescripcion(descripcion);
        l.setCantidad(cantidad);
        l.setValorUnitario(valorUnit);
        l.setValorTotal(valorUnit.multiply(BigDecimal.valueOf(cantidad)));
        return l;
    }

    private FacturaDto toDto(Factura f) {
        FacturaDto dto = new FacturaDto();
        dto.setId(f.getId());
        dto.setNumeroFactura(f.getNumeroFactura());
        dto.setNombrePaciente(f.getPaciente() != null ? f.getPaciente().getNombreCompleto() : "");
        dto.setFechaEmision(f.getFechaEmision() != null
            ? f.getFechaEmision().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : "");
        dto.setSubtotal(f.getSubtotal());
        dto.setCopago(f.getCopago());
        dto.setTotal(f.getTotal());
        dto.setEstado(f.getEstado() != null ? f.getEstado().name() : "");

        if (f.getLineas() != null) {
            dto.setLineas(f.getLineas().stream().map(l -> {
                LineaFacturaDto ld = new LineaFacturaDto();
                ld.setTipoServicio(l.getTipoServicio());
                ld.setDescripcion(l.getDescripcion());
                ld.setCantidad(l.getCantidad());
                ld.setValorUnitario(l.getValorUnitario());
                ld.setValorTotal(l.getValorTotal());
                return ld;
            }).collect(Collectors.toList()));
        }
        return dto;
    }

    private PerfilUsuarioDto toPerfilDto(Usuario u) {
        PerfilUsuarioDto dto = new PerfilUsuarioDto();
        dto.setId(u.getId());
        dto.setNombreCompleto(u.getNombreCompleto());
        dto.setCorreo(u.getCorreo());
        dto.setTelefono(u.getTelefono());
        dto.setRol(u.getRol() != null ? u.getRol().name() : "");
        dto.setTipoDocumento(u.getTipoDocumento() != null ? u.getTipoDocumento().name() : "");
        dto.setNumeroDocumento(u.getNumeroDocumento());
        dto.setFechaRegistro(u.getFechaRegistro() != null
            ? u.getFechaRegistro().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : "");
        dto.setNotificacionesEmail(true);
        dto.setNotificacionesSms(false);
        return dto;
    }

    private CitaEspecialidadDto especialidad(String nombre, long cantidad, String color) {
        CitaEspecialidadDto d = new CitaEspecialidadDto();
        d.setEspecialidad(nombre); d.setCantidad(cantidad); d.setColor(color);
        return d;
    }

    private IngresosMesDto ingresos(String mes, BigDecimal total) {
        IngresosMesDto d = new IngresosMesDto();
        d.setMes(mes); d.setTotal(total);
        return d;
    }

    private PacienteTurnoDto turno(Long id, String nombre, String servicio, String cama,
                                    String estado, String diagnostico,
                                    boolean medPendiente, String proxMed) {
        PacienteTurnoDto d = new PacienteTurnoDto();
        d.setId(id); d.setNombre(nombre); d.setServicio(servicio); d.setCama(cama);
        d.setEstadoSalud(estado); d.setDiagnosticoPrincipal(diagnostico);
        d.setMedicacionPendiente(medPendiente); d.setProximaMedicacion(proxMed);
        return d;
    }

    private String nvl(String val, String fallback) {
        return (val != null && !val.isBlank()) ? val : fallback;
    }
}
