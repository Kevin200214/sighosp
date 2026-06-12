package com.sighosp.config;

import com.sighosp.entity.*;
import com.sighosp.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.ArrayList;

/**
 * Inicializador de datos de prueba.
 * Sprint 1: Usuarios base
 * Sprint 2: Perfiles médicos, disponibilidad y citas de prueba
 * Sprint 3: HCE, signos vitales y prescripciones de prueba
 * Sprint 4: Telemedicina, laboratorio y farmacia
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UsuarioRepository usuarioRepository;
    private final PerfilMedicoRepository perfilMedicoRepository;
    private final DisponibilidadMedicaRepository disponibilidadRepository;
    private final CitaRepository citaRepository;
    private final HistoriaClinicaRepository hceRepository;
    private final SignosVitalesRepository signosRepository;
    private final PrescripcionRepository prescripcionRepository;
    private final OrdenLaboratorioRepository ordenLabRepository;
    private final ResultadoLaboratorioRepository resultadoLabRepository;
    private final MedicamentoInventarioRepository medicamentoRepository;
    private final DispensacionRepository dispensacionRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepository,
                           PerfilMedicoRepository perfilMedicoRepository,
                           DisponibilidadMedicaRepository disponibilidadRepository,
                           CitaRepository citaRepository,
                           HistoriaClinicaRepository hceRepository,
                           SignosVitalesRepository signosRepository,
                           PrescripcionRepository prescripcionRepository,
                           OrdenLaboratorioRepository ordenLabRepository,
                           ResultadoLaboratorioRepository resultadoLabRepository,
                           MedicamentoInventarioRepository medicamentoRepository,
                           DispensacionRepository dispensacionRepository,
                           PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.perfilMedicoRepository = perfilMedicoRepository;
        this.disponibilidadRepository = disponibilidadRepository;
        this.citaRepository = citaRepository;
        this.hceRepository = hceRepository;
        this.signosRepository = signosRepository;
        this.prescripcionRepository = prescripcionRepository;
        this.ordenLabRepository = ordenLabRepository;
        this.resultadoLabRepository = resultadoLabRepository;
        this.medicamentoRepository = medicamentoRepository;
        this.dispensacionRepository = dispensacionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            log.info("=== SIGHOSP Sprint 3: Cargando datos de prueba ===");

            // --- Sprint 1: Usuarios ---
            Usuario paciente = crearUsuario("Ana María Torres Gómez", "1098765432",
                    TipoDocumento.CC, "paciente@sighosp.com", "3001234567", Role.PACIENTE, "Paciente1!");

            Usuario medico1 = crearUsuario("Dr. Carlos Andrés Mendoza Rivera", "79654321",
                    TipoDocumento.CC, "medico@sighosp.com", "3109876543", Role.MEDICO, "Medico123!");

            Usuario medico2 = crearUsuario("Dra. Danna Yineth Vásquez Ruiz", "1098234567",
                    TipoDocumento.CC, "danna@sighosp.com", "3004567890", Role.MEDICO, "Danna123!");

            Usuario medico3 = crearUsuario("Dr. Luis Fernando Ríos Peña", "80123456",
                    TipoDocumento.CC, "medico3@sighosp.com", "3156789012", Role.MEDICO, "Medico3!");

            Usuario enfermero = crearUsuario("Laura Patricia Sánchez Cruz", "1094567890",
                    TipoDocumento.CC, "enfermero@sighosp.com", "3205678901", Role.ENFERMERO, "Enferm123!");

            crearUsuario("Jorge Hernández López", "80456789",
                    TipoDocumento.CC, "admin.hosp@sighosp.com", "3112345678", Role.ADMINISTRATIVO, "Admin123!");

            crearUsuario("Kevin Alberto Calderón Gómez", "1002345678",
                    TipoDocumento.CC, "superadmin@sighosp.com", "3187654321", Role.ADMINISTRADOR, "Super123!");

            Usuario paciente2 = crearUsuario("Pedro José Ramírez López", "1005678901",
                    TipoDocumento.CC, "paciente2@sighosp.com", "3187654320", Role.PACIENTE, "Pedro123!");

            // Sprint 4: Farmacéutico y Laboratorista
            Usuario farmaceutico = crearUsuario("Gloria Esperanza Mora Cárdenas", "52345678",
                    TipoDocumento.CC, "farmaceutico@sighosp.com", "3156789012", Role.FARMACEUTICO, "Farma123!");

            Usuario laboratorista = crearUsuario("Andrés Felipe Rodríguez Pinto", "1090345678",
                    TipoDocumento.CC, "laboratorio@sighosp.com", "3167890123", Role.LABORATORISTA, "Lab12345!");

            // --- Sprint 2: Perfiles médicos ---
            crearPerfilMedico(medico1, Especialidad.MEDICINA_GENERAL,
                    "RM-12345", "Médico general con 10 años de experiencia en atención primaria.", 30, true);
            crearPerfilMedico(medico2, Especialidad.PEDIATRIA,
                    "RM-67890", "Pediatra especializada en desarrollo infantil y neonatología.", 30, true);
            crearPerfilMedico(medico3, Especialidad.CARDIOLOGIA,
                    "RM-11223", "Cardiólogo con subespecialidad en arritmias y ecocardiografía.", 45, true);

            // --- Sprint 2: Disponibilidad médica ---
            crearDisponibilidad(medico1, DayOfWeek.MONDAY,    LocalTime.of(8,0),  LocalTime.of(12,0));
            crearDisponibilidad(medico1, DayOfWeek.MONDAY,    LocalTime.of(14,0), LocalTime.of(17,0));
            crearDisponibilidad(medico1, DayOfWeek.TUESDAY,   LocalTime.of(8,0),  LocalTime.of(12,0));
            crearDisponibilidad(medico1, DayOfWeek.TUESDAY,   LocalTime.of(14,0), LocalTime.of(17,0));
            crearDisponibilidad(medico1, DayOfWeek.WEDNESDAY, LocalTime.of(8,0),  LocalTime.of(12,0));
            crearDisponibilidad(medico1, DayOfWeek.THURSDAY,  LocalTime.of(8,0),  LocalTime.of(12,0));
            crearDisponibilidad(medico1, DayOfWeek.THURSDAY,  LocalTime.of(14,0), LocalTime.of(17,0));
            crearDisponibilidad(medico1, DayOfWeek.FRIDAY,    LocalTime.of(8,0),  LocalTime.of(11,0));
            crearDisponibilidad(medico2, DayOfWeek.TUESDAY,   LocalTime.of(8,0),  LocalTime.of(13,0));
            crearDisponibilidad(medico2, DayOfWeek.THURSDAY,  LocalTime.of(8,0),  LocalTime.of(13,0));
            crearDisponibilidad(medico2, DayOfWeek.SATURDAY,  LocalTime.of(8,0),  LocalTime.of(12,0));
            crearDisponibilidad(medico3, DayOfWeek.MONDAY,    LocalTime.of(9,0),  LocalTime.of(13,0));
            crearDisponibilidad(medico3, DayOfWeek.WEDNESDAY, LocalTime.of(9,0),  LocalTime.of(13,0));
            crearDisponibilidad(medico3, DayOfWeek.FRIDAY,    LocalTime.of(9,0),  LocalTime.of(13,0));

            // --- Sprint 2: Citas de prueba ---
            LocalDate hoy = LocalDate.now();
            LocalDate proximoLunes  = hoy.with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY));
            LocalDate proximoMartes = hoy.with(TemporalAdjusters.nextOrSame(DayOfWeek.TUESDAY));

            crearCita(paciente, medico1, proximoLunes, LocalTime.of(8,0), LocalTime.of(8,30),
                    Cita.ModalidadCita.PRESENCIAL, Cita.EstadoCita.CONFIRMADA,
                    "Control de hipertensión arterial", Cita.PrioridadCita.NORMAL);
            crearCita(paciente, medico1, proximoLunes, LocalTime.of(9,0), LocalTime.of(9,30),
                    Cita.ModalidadCita.TELEMEDICINA, Cita.EstadoCita.CONFIRMADA,
                    "Revisión de resultados de laboratorio", Cita.PrioridadCita.NORMAL);
            crearCita(paciente2, medico1, proximoLunes, LocalTime.of(10,0), LocalTime.of(10,30),
                    Cita.ModalidadCita.PRESENCIAL, Cita.EstadoCita.PENDIENTE,
                    "Dolor abdominal recurrente", Cita.PrioridadCita.URGENTE);
            crearCita(paciente, medico2, proximoMartes, LocalTime.of(8,0), LocalTime.of(8,30),
                    Cita.ModalidadCita.PRESENCIAL, Cita.EstadoCita.CONFIRMADA,
                    "Consulta pediátrica control", Cita.PrioridadCita.NORMAL);

            Cita citaCompletada = crearCita(paciente, medico1, hoy.minusDays(7),
                    LocalTime.of(9,0), LocalTime.of(9,30),
                    Cita.ModalidadCita.PRESENCIAL, Cita.EstadoCita.COMPLETADA,
                    "Consulta general – gripe y fiebre", Cita.PrioridadCita.NORMAL);

            Cita citaCompletada2 = crearCita(paciente, medico1, hoy.minusDays(30),
                    LocalTime.of(10,0), LocalTime.of(10,30),
                    Cita.ModalidadCita.PRESENCIAL, Cita.EstadoCita.COMPLETADA,
                    "Control hipertensión y diabetes", Cita.PrioridadCita.NORMAL);

            Cita citaCancelada = crearCita(paciente, medico3, hoy.minusDays(3),
                    LocalTime.of(10,0), LocalTime.of(10,45),
                    Cita.ModalidadCita.PRESENCIAL, Cita.EstadoCita.CANCELADA,
                    "Control cardiológico", Cita.PrioridadCita.NORMAL);
            citaCancelada.setMotivoCancelacion("El paciente no pudo asistir por motivos laborales.");
            citaRepository.save(citaCancelada);

            // --- Sprint 3: Historia Clínica de prueba ---
            HistoriaClinica hce1 = crearHce(
                    paciente, medico1, citaCompletada,
                    "Consulta por síntomas gripales con fiebre de 38.5°C hace 3 días",
                    "Paciente refiere fiebre, malestar general, rinorrea y tos seca desde hace 3 días. Niega dificultad respiratoria.",
                    "Temperatura 38.5°C, FR normal, orofaringe hiperémica, amígdalas sin exudado. Pulmones limpios.",
                    "J06.9", "Infección aguda de las vías respiratorias superiores, no especificada",
                    "Reposo relativo por 3 días. Hidratación abundante. Acetaminofén 500mg cada 8 horas si fiebre > 38°C. Control si persiste fiebre más de 5 días.",
                    "Evolución favorable esperada. Paciente con buen estado general.",
                    HistoriaClinica.EstadoEpisodio.CERRADO);

            HistoriaClinica hce2 = crearHce(
                    paciente, medico1, citaCompletada2,
                    "Control de hipertensión arterial y diabetes mellitus tipo 2",
                    "Paciente con HTA y DM2 en control. Refiere buena adherencia al tratamiento. Última PA en casa 135/85. Glucemias matutinas 110-130 mg/dL.",
                    "TA 138/88 mmHg, FC 72 lpm. Peso 78kg. Examen neurológico sin alteraciones. Pies sin lesiones.",
                    "I10", "Hipertensión esencial (primaria)",
                    "Continuar Losartán 50mg/día + Metformina 500mg c/12h. Solicitar HbA1c y perfil lipídico. Dieta hiposódica e hipoglucémica. Control en 30 días.",
                    "Paciente con control aceptable. Se refuerza adherencia terapéutica y modificación de hábitos.",
                    HistoriaClinica.EstadoEpisodio.CERRADO);

            // Signos vitales para hce1
            crearSignosVitales(hce1, enfermero, 38.5, 128, 84, 88, 96, 18, 65.0, 160.0, null);

            // Signos vitales para hce2
            crearSignosVitales(hce2, enfermero, 36.8, 138, 88, 72, 97, 16, 78.0, 168.0, 125);

            // Prescripción para hce1
            crearPrescripcion(hce1, medico1, paciente,
                    "J06.9 – Infección aguda vías respiratorias superiores",
                    List.of(
                        new String[]{"Acetaminofén","500mg","Tableta","1 tableta","Oral","Cada 8 horas si fiebre > 38°C","5 días","Tomar con abundante agua","3"},
                        new String[]{"Loratadina","10mg","Tableta","1 tableta","Oral","Una vez al día","5 días","Puede causar somnolencia","5"}
                    ));

            // Prescripción para hce2
            crearPrescripcion(hce2, medico1, paciente,
                    "I10 – HTA + E11.9 – DM2",
                    List.of(
                        new String[]{"Losartán","50mg","Tableta","1 tableta","Oral","Una vez al día en la mañana","Indefinido","No suspender sin indicación médica","30"},
                        new String[]{"Metformina","500mg","Tableta","1 tableta","Oral","Cada 12 horas con alimentos","Indefinido","Tomar con alimentos para evitar náuseas","60"},
                        new String[]{"Ácido Acetilsalicílico","100mg","Tableta","1 tableta","Oral","Una vez al día","Indefinido","Tomar después del desayuno","30"}
                    ));

            log.info("=== Sprint 3: HCE, signos vitales y prescripciones cargados ===");

            // ====================================================
            // Sprint 4: Telemedicina, Laboratorio y Farmacia
            // ====================================================

            // Cita de telemedicina de prueba (F-24, F-25)
            Cita citaTele = new Cita();
            citaTele.setPaciente(paciente);
            citaTele.setMedico(medico1);
            citaTele.setFechaCita(LocalDate.now().plusDays(1));
            citaTele.setHoraInicio(java.time.LocalTime.of(10, 0));
            citaTele.setHoraFin(java.time.LocalTime.of(10, 30));
            citaTele.setModalidad(Cita.ModalidadCita.TELEMEDICINA);
            citaTele.setEstado(Cita.EstadoCita.CONFIRMADA);
            citaTele.setMotivoConsulta("Control de hipertensión arterial vía telemedicina");
            citaTele.setPrioridad(Cita.PrioridadCita.NORMAL);
            citaTele = citaRepository.save(citaTele);
            log.info("  Cita telemedicina ID={} creada", citaTele.getId());

            // F-29: Inventario de Farmacia
            crearMedicamentoInventario("Losartán 50mg", "C09CA01", "Tableta", "50mg", 150, 20,
                    LocalDate.now().plusYears(2));
            crearMedicamentoInventario("Metformina 500mg", "A10BA02", "Tableta", "500mg", 200, 30,
                    LocalDate.now().plusYears(1));
            crearMedicamentoInventario("Ibuprofeno 400mg", "M01AE01", "Tableta", "400mg", 8, 10,
                    LocalDate.now().plusMonths(8));  // bajo stock
            crearMedicamentoInventario("Amoxicilina 500mg", "J01CA04", "Cápsula", "500mg", 120, 25,
                    LocalDate.now().plusMonths(2));  // por vencer
            crearMedicamentoInventario("Omeprazol 20mg", "A02BC01", "Cápsula", "20mg", 0, 15,
                    LocalDate.now().plusYears(1));   // agotado
            crearMedicamentoInventario("Atorvastatina 40mg", "C10AA05", "Tableta", "40mg", 90, 20,
                    LocalDate.now().plusYears(2));
            log.info("  Inventario farmacia: 6 medicamentos cargados");

            // F-27: Orden de laboratorio de prueba
            OrdenLaboratorio orden = new OrdenLaboratorio();
            orden.setHistoriaClinica(hce1);
            orden.setMedico(medico1);
            orden.setPaciente(paciente);
            orden.setIndicaciones("Ayuno de 8 horas previo a la toma de muestra");
            orden = ordenLabRepository.save(orden);

            // F-28: Resultados de laboratorio
            crearResultado(orden, "2345-7", "Glucosa en ayunas", "95", "mg/dL", "70-100",
                    ResultadoLaboratorio.EstadoResultado.NORMAL, enfermero);
            crearResultado(orden, "2093-3", "Creatinina sérica", "1.8", "mg/dL", "0.7-1.3",
                    ResultadoLaboratorio.EstadoResultado.ANORMAL, enfermero);
            crearResultado(orden, "13457-7", "Hemoglobina glicosilada HbA1c", "7.2", "%", "<6.5",
                    ResultadoLaboratorio.EstadoResultado.ANORMAL, enfermero);
            crearResultado(orden, "1751-7", "Proteína C Reactiva", null, "mg/L", "<5.0",
                    ResultadoLaboratorio.EstadoResultado.PENDIENTE, null);

            orden.setEstado(OrdenLaboratorio.EstadoOrden.EN_PROCESO);
            ordenLabRepository.save(orden);
            log.info("  Orden laboratorio ID={} con 4 exámenes cargada", orden.getId());

            log.info("=== Sprint 4: Telemedicina, Laboratorio y Farmacia cargados ===");
            log.info("=== Usuarios demo ===");
            log.info("  Paciente:      paciente@sighosp.com     / Paciente1!");
            log.info("  Médico:        medico@sighosp.com       / Medico123!");
            log.info("  Enfermero:     enfermero@sighosp.com    / Enferm123!");
            log.info("  Farmacéutico:  farmaceutico@sighosp.com / Farma123!");
            log.info("  Admin:         superadmin@sighosp.com   / Super123!");
        } else {
            log.info("=== SIGHOSP: Base de datos ya inicializada ({} usuarios) ===",
                    usuarioRepository.count());
        }
    }

    private Usuario crearUsuario(String nombre, String documento, TipoDocumento tipoDoc,
                                  String correo, String telefono, Role rol, String password) {
        Usuario usuario = new Usuario();
        usuario.setNombreCompleto(nombre);
        usuario.setNumeroDocumento(documento);
        usuario.setTipoDocumento(tipoDoc);
        usuario.setCorreo(correo);
        usuario.setTelefono(telefono);
        usuario.setRol(rol);
        usuario.setPasswordHash(passwordEncoder.encode(password));
        usuario.setActivo(true);
        Usuario saved = usuarioRepository.save(usuario);
        log.info("  + {} – {} ({})", rol, correo, nombre);
        return saved;
    }

    private void crearPerfilMedico(Usuario medico, Especialidad esp, String registro,
                                    String desc, int duracion, boolean telemed) {
        PerfilMedico pm = new PerfilMedico();
        pm.setUsuario(medico); pm.setEspecialidad(esp); pm.setRegistroMedico(registro);
        pm.setDescripcion(desc); pm.setDuracionCitaMin(duracion); pm.setAceptaTelemedicina(telemed);
        perfilMedicoRepository.save(pm);
    }

    private void crearDisponibilidad(Usuario medico, DayOfWeek dia, LocalTime inicio, LocalTime fin) {
        DisponibilidadMedica d = new DisponibilidadMedica();
        d.setMedico(medico); d.setDiaSemana(dia);
        d.setHoraInicio(inicio); d.setHoraFin(fin); d.setActivo(true);
        disponibilidadRepository.save(d);
    }

    private Cita crearCita(Usuario paciente, Usuario medico, LocalDate fecha,
                            LocalTime inicio, LocalTime fin, Cita.ModalidadCita modalidad,
                            Cita.EstadoCita estado, String motivo, Cita.PrioridadCita prioridad) {
        Cita cita = new Cita();
        cita.setPaciente(paciente); cita.setMedico(medico);
        cita.setFechaCita(fecha); cita.setHoraInicio(inicio); cita.setHoraFin(fin);
        cita.setModalidad(modalidad); cita.setEstado(estado);
        cita.setMotivoConsulta(motivo); cita.setPrioridad(prioridad);
        cita.setNotificacionEnviada(true);
        return citaRepository.save(cita);
    }

    private HistoriaClinica crearHce(Usuario paciente, Usuario medico, Cita cita,
                                      String motivo, String anamnesis, String examenFisico,
                                      String cie10Cod, String cie10Desc, String plan,
                                      String obs, HistoriaClinica.EstadoEpisodio estado) {
        HistoriaClinica hce = new HistoriaClinica();
        hce.setPaciente(paciente); hce.setMedico(medico); hce.setCita(cita);
        hce.setMotivoConsulta(motivo); hce.setAnamnesis(anamnesis);
        hce.setExamenFisico(examenFisico); hce.setCie10Codigo(cie10Cod);
        hce.setCie10Descripcion(cie10Desc); hce.setPlanTratamiento(plan);
        hce.setObservaciones(obs); hce.setEstado(estado);
        return hceRepository.save(hce);
    }

    private void crearSignosVitales(HistoriaClinica hce, Usuario registradoPor,
                                     double temp, int pSist, int pDias, int fc,
                                     int spo2, int fr, double peso, double talla,
                                     Integer glucemia) {
        SignosVitales sv = new SignosVitales();
        sv.setHistoriaClinica(hce); sv.setRegistradoPor(registradoPor);
        sv.setTemperatura(temp); sv.setPresionSistolica(pSist);
        sv.setPresionDiastolica(pDias); sv.setFrecuenciaCardiaca(fc);
        sv.setSaturacionOxigeno(spo2); sv.setFrecuenciaRespiratoria(fr);
        sv.setPesoKg(peso); sv.setTallaCm(talla); sv.setGlucemia(glucemia);
        sv.calcularEstado();
        signosRepository.save(sv);
    }

    private void crearPrescripcion(HistoriaClinica hce, Usuario medico, Usuario paciente,
                                    String diagnostico, List<String[]> meds) {
        Prescripcion p = new Prescripcion();
        p.setHistoriaClinica(hce); p.setMedico(medico); p.setPaciente(paciente);
        p.setDiagnosticoReferencia(diagnostico);

        List<LineaMedicamento> lineas = meds.stream().map(m -> {
            LineaMedicamento lm = new LineaMedicamento();
            lm.setPrescripcion(p);
            lm.setNombreMedicamento(m[0]); lm.setConcentracion(m[1]);
            lm.setFormaFarmaceutica(m[2]); lm.setDosis(m[3]);
            lm.setViaAdministracion(m[4]); lm.setFrecuencia(m[5]);
            lm.setDuracion(m[6]); lm.setIndicacionesEspeciales(m[7]);
            lm.setCantidadDispensar(Integer.parseInt(m[8]));
            return lm;
        }).collect(java.util.stream.Collectors.toList());

        p.setMedicamentos(lineas);
        prescripcionRepository.save(p);
    }

    private void crearMedicamentoInventario(String nombre, String codigoAtc,
            String forma, String concentracion, int stock, int stockMin, LocalDate vencimiento) {
        MedicamentoInventario m = new MedicamentoInventario();
        m.setNombreMedicamento(nombre);
        m.setCodigoAtc(codigoAtc);
        m.setFormaFarmaceutica(forma);
        m.setConcentracion(concentracion);
        m.setStockDisponible(stock);
        m.setStockMinimo(stockMin);
        m.setFechaVencimiento(vencimiento);
        // Calcular estado
        if (stock <= 0) {
            m.setEstado(MedicamentoInventario.EstadoMedicamento.AGOTADO);
        } else if (vencimiento.isBefore(LocalDate.now())) {
            m.setEstado(MedicamentoInventario.EstadoMedicamento.VENCIDO);
        } else if (vencimiento.isBefore(LocalDate.now().plusMonths(3))) {
            m.setEstado(MedicamentoInventario.EstadoMedicamento.POR_VENCER);
        } else {
            m.setEstado(MedicamentoInventario.EstadoMedicamento.DISPONIBLE);
        }
        medicamentoRepository.save(m);
    }

    private void crearResultado(OrdenLaboratorio orden, String loinc, String nombre,
            String valor, String unidad, String rango,
            ResultadoLaboratorio.EstadoResultado estado, Usuario registradoPor) {
        ResultadoLaboratorio r = new ResultadoLaboratorio();
        r.setOrden(orden);
        r.setLoincCodigo(loinc);
        r.setNombreExamen(nombre);
        r.setValorResultado(valor);
        r.setUnidadMedida(unidad);
        r.setRangoReferencia(rango);
        r.setEstadoResultado(estado);
        r.setRegistradoPor(registradoPor);
        resultadoLabRepository.save(r);
    }
}
