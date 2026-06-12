package com.sighosp.service;

import com.sighosp.dto.DashboardDtos.*;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio de Dashboards por Rol – SIGHOSP Sprint 1.
 *
 * Retorna datos de prueba estructurados para la demo del Sprint Review.
 * En Sprints 2-5 estos métodos se conectarán a los repositorios reales
 * de Citas, HCE, Laboratorio y Farmacia.
 *
 * NOTA: Se eliminó el uso de .builder() de Lombok para evitar problemas de
 * annotation processing en el IDE. Se usa setters directamente (@Data genera getters/setters).
 *
 * Sprint 1:
 * - F-04: Dashboard Paciente (tarjetas: próxima cita, resultado, medicamentos)
 * - F-05: Dashboard Médico  (citas del día, alertas clínicas, pacientes en espera)
 * - F-06: Menú lateral responsivo (módulos accesibles por rol)
 */
@Service
public class DashboardService {

    // ============================
    // F-04 – Dashboard Paciente
    // ============================

    public DashboardPacienteDto getDashboardPaciente(String nombrePaciente) {
        DashboardPacienteDto dto = new DashboardPacienteDto();
        dto.setNombrePaciente(nombrePaciente);
        dto.setAvatarUrl(null);
        dto.setProximaCita(getProximaCitaMuestra());
        dto.setUltimoResultado(getUltimoResultadoMuestra());
        dto.setMedicamentosActivos(getMedicamentosActivosMuestra());
        dto.setModulosMenu(getMenuPaciente());
        return dto;
    }

    private ProximaCitaDto getProximaCitaMuestra() {
        ProximaCitaDto dto = new ProximaCitaDto();
        dto.setFecha("2026-05-20");
        dto.setHora("10:30");
        dto.setMedico("Dr. Carlos Mendoza");
        dto.setEspecialidad("Medicina General");
        dto.setModalidad("PRESENCIAL");
        dto.setEstado("CONFIRMADA");
        return dto;
    }

    private ResultadoLaboratorioDto getUltimoResultadoMuestra() {
        ResultadoLaboratorioDto dto = new ResultadoLaboratorioDto();
        dto.setExamen("Hemograma Completo");
        dto.setFecha("2026-05-10");
        dto.setResultado("Hemoglobina: 13.5 g/dL");
        dto.setEstado("NORMAL");
        return dto;
    }

    private List<MedicamentoActivoDto> getMedicamentosActivosMuestra() {
        MedicamentoActivoDto m1 = new MedicamentoActivoDto();
        m1.setNombre("Metformina 500mg");
        m1.setDosis("500 mg");
        m1.setFrecuencia("Cada 12 horas con alimentos");
        m1.setHasta("2026-06-15");

        MedicamentoActivoDto m2 = new MedicamentoActivoDto();
        m2.setNombre("Losartán 50mg");
        m2.setDosis("50 mg");
        m2.setFrecuencia("Una vez al día en la mañana");
        m2.setHasta("2026-06-30");

        return List.of(m1, m2);
    }

    private List<ModuloMenuDto> getMenuPaciente() {
        return List.of(
            modulo("Inicio",                    "home",           "/dashboard-paciente.html", true,  true),
            modulo("Agendar Cita",              "calendar",       "/agendar-cita.html",       false, true),
            modulo("Mis Citas",                 "calendar-check", "/mis-citas.html",          false, true),
            modulo("Mi Historia Clínica",       "file-medical",   "/mi-hce.html",             false, true),
            modulo("Mis Medicamentos",          "pills",          "/mis-prescripciones.html", false, true),
            // Sprint 4
            modulo("Sala de Espera Virtual",    "video",          "/sala-espera.html",        false, true),
            modulo("Resultados de Laboratorio", "flask",          "/mis-resultados-laboratorio.html", false, true),
            // Sprint 5
            modulo("Mis Facturas",              "receipt",        "/mis-facturas.html",       false, true),
            modulo("Mi Perfil",                 "user-circle",    "/perfil.html",             false, true)
        );
    }

    // ============================
    // F-05 – Dashboard Médico
    // ============================

    public DashboardMedicoDto getDashboardMedico(String nombreMedico) {
        List<CitaDiaDto> citasHoy = getCitasDelDiaMuestra();
        long completadas = citasHoy.stream().filter(c -> "COMPLETADA".equals(c.getEstado())).count();
        long pendientes  = citasHoy.stream().filter(c -> "PENDIENTE".equals(c.getEstado())).count();

        DashboardMedicoDto dto = new DashboardMedicoDto();
        dto.setNombreMedico(nombreMedico);
        dto.setEspecialidad("Medicina General");
        dto.setAvatarUrl(null);
        dto.setCitasDelDia(citasHoy);
        dto.setTotalCitasHoy(citasHoy.size());
        dto.setCitasCompletadas((int) completadas);
        dto.setCitasPendientes((int) pendientes);
        dto.setAlertasClinicas(getAlertasClinicasMuestra());
        dto.setPacientesEnEspera(getPacientesEnEspera());
        dto.setModulosMenu(getMenuMedico());
        return dto;
    }

    private List<CitaDiaDto> getCitasDelDiaMuestra() {
        return List.of(
            cita(1L, "08:00", "María González",  "Control diabetes",           "PRESENCIAL",  "COMPLETADA"),
            cita(2L, "08:30", "Luis Ramírez",    "Dolor abdominal",            "PRESENCIAL",  "COMPLETADA"),
            cita(3L, "09:00", "Ana Torres",      "Control hipertensión",       "PRESENCIAL",  "EN_ATENCION"),
            cita(4L, "09:30", "Pedro Gómez",     "Cefalea recurrente",         "PRESENCIAL",  "PENDIENTE"),
            cita(5L, "10:00", "Carmen Vega",     "Seguimiento post-quirúrgico","TELEMEDICINA","PENDIENTE"),
            cita(6L, "10:30", "Jorge Suárez",    "Resultados laboratorio",     "PRESENCIAL",  "PENDIENTE")
        );
    }

    private List<AlertaClinicaDto> getAlertasClinicasMuestra() {
        AlertaClinicaDto a1 = new AlertaClinicaDto();
        a1.setTipo("RESULTADO_CRITICO");
        a1.setPaciente("María González");
        a1.setDescripcion("Glucemia en ayunas: 320 mg/dL – Requiere ajuste de tratamiento");
        a1.setSeveridad("ALTA");
        a1.setHora("07:45");

        AlertaClinicaDto a2 = new AlertaClinicaDto();
        a2.setTipo("ALERGIA");
        a2.setPaciente("Pedro Gómez");
        a2.setDescripcion("Paciente alérgico a Penicilina y AINEs – Verificar prescripción");
        a2.setSeveridad("MEDIA");
        a2.setHora("08:55");

        return List.of(a1, a2);
    }

    private List<PacienteEsperaDto> getPacientesEnEspera() {
        PacienteEsperaDto p1 = new PacienteEsperaDto();
        p1.setId(4L);
        p1.setNombre("Pedro Gómez");
        p1.setTiempoEspera("5 min");
        p1.setMotivoConsulta("Cefalea recurrente");

        PacienteEsperaDto p2 = new PacienteEsperaDto();
        p2.setId(5L);
        p2.setNombre("Carmen Vega");
        p2.setTiempoEspera("12 min");
        p2.setMotivoConsulta("Seguimiento post-quirúrgico");

        return List.of(p1, p2);
    }

    private List<ModuloMenuDto> getMenuMedico() {
        return List.of(
            modulo("Inicio",               "home",             "/dashboard-medico.html",          true,  true),
            modulo("Mi Agenda",            "calendar-check",   "/agenda-medico.html",             false, true),
            modulo("Disponibilidad",       "calendar",         "/disponibilidad-medico.html",     false, true),
            modulo("Historia Clínica",     "file-medical-alt", "/hce-medico.html",                false, true),
            modulo("Prescripción Digital", "prescription",     "/prescripcion.html",              false, true),
            modulo("Signos Vitales",       "flask",            "/signos-vitales.html",            false, true),
            modulo("Alertas Clínicas",     "bell-exclamation", "/alertas-clinicas.html",          false, true),
            // Sprint 4
            modulo("Telemedicina",         "video",            "/consulta-telemedicina.html",     false, true),
            modulo("Laboratorio",          "flask",            "/laboratorio-medico.html",        false, true),
            modulo("Farmacia",             "pills",            "/farmacia.html",                  false, true),
            // Sprint 5
            modulo("Facturación",          "file-invoice",     "/facturacion-medico.html",        false, true),
            modulo("Reportes",             "chart-bar",        "/reportes.html",                  false, true),
            modulo("Mi Perfil",            "user-circle",      "/perfil.html",                    false, true)
        );
    }

    // ============================
    // Helpers privados
    // ============================

    private ModuloMenuDto modulo(String nombre, String icono, String ruta,
                                  boolean activo, boolean disponible) {
        ModuloMenuDto m = new ModuloMenuDto();
        m.setNombre(nombre);
        m.setIcono(icono);
        m.setRuta(ruta);
        m.setActivo(activo);
        m.setDisponible(disponible);
        return m;
    }

    private CitaDiaDto cita(Long id, String hora, String paciente,
                             String motivo, String modalidad, String estado) {
        CitaDiaDto c = new CitaDiaDto();
        c.setId(id);
        c.setHora(hora);
        c.setPaciente(paciente);
        c.setMotivoConsulta(motivo);
        c.setModalidad(modalidad);
        c.setEstado(estado);
        return c;
    }
}
