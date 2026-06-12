package com.sighosp.dto;

import com.sighosp.entity.Cita;
import com.sighosp.entity.Especialidad;
import jakarta.validation.constraints.*;
import java.util.List;

/**
 * DTOs del módulo de Citas – SIGHOSP Sprint 2.
 * Sin Lombok para máxima compatibilidad.
 */
public class CitaDtos {

    // ================================================
    // REQUEST: Agendar cita (F-09)
    // ================================================
    public static class AgendarCitaRequest {
        @NotNull(message = "El ID del médico es obligatorio")
        private Long medicoId;

        @NotBlank(message = "La fecha es obligatoria")
        @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "Formato de fecha: YYYY-MM-DD")
        private String fechaCita;

        @NotBlank(message = "La hora es obligatoria")
        @Pattern(regexp = "\\d{2}:\\d{2}", message = "Formato de hora: HH:mm")
        private String horaInicio;

        @NotNull(message = "La modalidad es obligatoria")
        private Cita.ModalidadCita modalidad;

        @NotBlank(message = "El motivo de consulta es obligatorio")
        @Size(min = 5, max = 500, message = "El motivo debe tener entre 5 y 500 caracteres")
        private String motivoConsulta;

        private Cita.PrioridadCita prioridad = Cita.PrioridadCita.NORMAL;

        public Long getMedicoId() { return medicoId; }
        public void setMedicoId(Long medicoId) { this.medicoId = medicoId; }
        public String getFechaCita() { return fechaCita; }
        public void setFechaCita(String fechaCita) { this.fechaCita = fechaCita; }
        public String getHoraInicio() { return horaInicio; }
        public void setHoraInicio(String horaInicio) { this.horaInicio = horaInicio; }
        public Cita.ModalidadCita getModalidad() { return modalidad; }
        public void setModalidad(Cita.ModalidadCita modalidad) { this.modalidad = modalidad; }
        public String getMotivoConsulta() { return motivoConsulta; }
        public void setMotivoConsulta(String motivoConsulta) { this.motivoConsulta = motivoConsulta; }
        public Cita.PrioridadCita getPrioridad() { return prioridad; }
        public void setPrioridad(Cita.PrioridadCita prioridad) { this.prioridad = prioridad; }
    }

    // ================================================
    // REQUEST: Cancelar cita (F-11)
    // ================================================
    public static class CancelarCitaRequest {
        @NotBlank(message = "El motivo de cancelación es obligatorio")
        @Size(min = 5, max = 300)
        private String motivoCancelacion;

        public String getMotivoCancelacion() { return motivoCancelacion; }
        public void setMotivoCancelacion(String motivo) { this.motivoCancelacion = motivo; }
    }

    // ================================================
    // REQUEST: Reagendar cita (F-11)
    // ================================================
    public static class reagendarCitaRequest {
        @NotBlank
        @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}")
        private String nuevaFecha;

        @NotBlank
        @Pattern(regexp = "\\d{2}:\\d{2}")
        private String nuevaHora;

        @Size(max = 300)
        private String motivo;

        public String getNuevaFecha() { return nuevaFecha; }
        public void setNuevaFecha(String f) { this.nuevaFecha = f; }
        public String getNuevaHora() { return nuevaHora; }
        public void setNuevaHora(String h) { this.nuevaHora = h; }
        public String getMotivo() { return motivo; }
        public void setMotivo(String m) { this.motivo = m; }
    }

    // ================================================
    // RESPONSE: Cita resumida (listados)
    // ================================================
    public static class CitaResumenDto {
        private Long id;
        private String codigoConfirmacion;
        private String fechaCita;
        private String horaInicio;
        private String horaFin;
        private String modalidad;
        private String estado;
        private String prioridad;
        private String motivoConsulta;
        private String nombreMedico;
        private String especialidadMedico;
        private String nombrePaciente;
        private String fechaCreacion;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getCodigoConfirmacion() { return codigoConfirmacion; }
        public void setCodigoConfirmacion(String c) { this.codigoConfirmacion = c; }
        public String getFechaCita() { return fechaCita; }
        public void setFechaCita(String f) { this.fechaCita = f; }
        public String getHoraInicio() { return horaInicio; }
        public void setHoraInicio(String h) { this.horaInicio = h; }
        public String getHoraFin() { return horaFin; }
        public void setHoraFin(String h) { this.horaFin = h; }
        public String getModalidad() { return modalidad; }
        public void setModalidad(String m) { this.modalidad = m; }
        public String getEstado() { return estado; }
        public void setEstado(String e) { this.estado = e; }
        public String getPrioridad() { return prioridad; }
        public void setPrioridad(String p) { this.prioridad = p; }
        public String getMotivoConsulta() { return motivoConsulta; }
        public void setMotivoConsulta(String m) { this.motivoConsulta = m; }
        public String getNombreMedico() { return nombreMedico; }
        public void setNombreMedico(String n) { this.nombreMedico = n; }
        public String getEspecialidadMedico() { return especialidadMedico; }
        public void setEspecialidadMedico(String e) { this.especialidadMedico = e; }
        public String getNombrePaciente() { return nombrePaciente; }
        public void setNombrePaciente(String n) { this.nombrePaciente = n; }
        public String getFechaCreacion() { return fechaCreacion; }
        public void setFechaCreacion(String f) { this.fechaCreacion = f; }
    }

    // ================================================
    // RESPONSE: Médico disponible (F-08)
    // ================================================
    public static class MedicoDisponibleDto {
        private Long id;
        private String nombreCompleto;
        private String especialidad;
        private String especialidadNombre;
        private boolean aceptaTelemedicina;
        private int duracionCitaMin;
        private String descripcion;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getNombreCompleto() { return nombreCompleto; }
        public void setNombreCompleto(String n) { this.nombreCompleto = n; }
        public String getEspecialidad() { return especialidad; }
        public void setEspecialidad(String e) { this.especialidad = e; }
        public String getEspecialidadNombre() { return especialidadNombre; }
        public void setEspecialidadNombre(String e) { this.especialidadNombre = e; }
        public boolean isAceptaTelemedicina() { return aceptaTelemedicina; }
        public void setAceptaTelemedicina(boolean a) { this.aceptaTelemedicina = a; }
        public int getDuracionCitaMin() { return duracionCitaMin; }
        public void setDuracionCitaMin(int d) { this.duracionCitaMin = d; }
        public String getDescripcion() { return descripcion; }
        public void setDescripcion(String d) { this.descripcion = d; }
    }

    // ================================================
    // RESPONSE: Slot disponible (F-09 calendario)
    // ================================================
    public static class SlotDisponibleDto {
        private String fecha;
        private String horaInicio;
        private String horaFin;
        private boolean disponible;

        public SlotDisponibleDto(String fecha, String horaInicio, String horaFin, boolean disponible) {
            this.fecha = fecha; this.horaInicio = horaInicio;
            this.horaFin = horaFin; this.disponible = disponible;
        }

        public String getFecha() { return fecha; }
        public String getHoraInicio() { return horaInicio; }
        public String getHoraFin() { return horaFin; }
        public boolean isDisponible() { return disponible; }
    }

    // ================================================
    // RESPONSE: Disponibilidad semanal (F-15)
    // ================================================
    public static class DisponibilidadDto {
        private String diaSemana;
        private String horaInicio;
        private String horaFin;
        private boolean activo;

        public DisponibilidadDto(String dia, String inicio, String fin, boolean activo) {
            this.diaSemana = dia; this.horaInicio = inicio;
            this.horaFin = fin; this.activo = activo;
        }

        public String getDiaSemana() { return diaSemana; }
        public String getHoraInicio() { return horaInicio; }
        public String getHoraFin() { return horaFin; }
        public boolean isActivo() { return activo; }
    }

    // ================================================
    // REQUEST: Configurar disponibilidad (F-15)
    // ================================================
    public static class ConfigDisponibilidadRequest {
        @NotBlank
        private String diaSemana; // MONDAY, TUESDAY...
        @NotBlank
        private String horaInicio; // HH:mm
        @NotBlank
        private String horaFin;
        private boolean activo = true;

        public String getDiaSemana() { return diaSemana; }
        public void setDiaSemana(String d) { this.diaSemana = d; }
        public String getHoraInicio() { return horaInicio; }
        public void setHoraInicio(String h) { this.horaInicio = h; }
        public String getHoraFin() { return horaFin; }
        public void setHoraFin(String h) { this.horaFin = h; }
        public boolean isActivo() { return activo; }
        public void setActivo(boolean a) { this.activo = a; }
    }

    // ================================================
    // RESPONSE: Confirmación de cita agendada (F-14)
    // ================================================
    public static class ConfirmacionCitaDto {
        private Long id;
        private String codigoConfirmacion;
        private String mensaje;
        private String fechaCita;
        private String horaInicio;
        private String nombreMedico;
        private String especialidad;
        private String modalidad;
        private String motivoConsulta;
        private String notificacionSimulada; // F-14: simula el correo

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getCodigoConfirmacion() { return codigoConfirmacion; }
        public void setCodigoConfirmacion(String c) { this.codigoConfirmacion = c; }
        public String getMensaje() { return mensaje; }
        public void setMensaje(String m) { this.mensaje = m; }
        public String getFechaCita() { return fechaCita; }
        public void setFechaCita(String f) { this.fechaCita = f; }
        public String getHoraInicio() { return horaInicio; }
        public void setHoraInicio(String h) { this.horaInicio = h; }
        public String getNombreMedico() { return nombreMedico; }
        public void setNombreMedico(String n) { this.nombreMedico = n; }
        public String getEspecialidad() { return especialidad; }
        public void setEspecialidad(String e) { this.especialidad = e; }
        public String getModalidad() { return modalidad; }
        public void setModalidad(String m) { this.modalidad = m; }
        public String getMotivoConsulta() { return motivoConsulta; }
        public void setMotivoConsulta(String m) { this.motivoConsulta = m; }
        public String getNotificacionSimulada() { return notificacionSimulada; }
        public void setNotificacionSimulada(String n) { this.notificacionSimulada = n; }
    }

    // ================================================
    // RESPONSE: Resumen semana del médico (F-12)
    // ================================================
    public static class AgendaSemanaDto {
        private String fechaInicio;
        private String fechaFin;
        private List<CitaResumenDto> citas;
        private int totalCitas;
        private int citasPendientes;
        private int citasCompletadas;
        private int citasCanceladas;

        public String getFechaInicio() { return fechaInicio; }
        public void setFechaInicio(String f) { this.fechaInicio = f; }
        public String getFechaFin() { return fechaFin; }
        public void setFechaFin(String f) { this.fechaFin = f; }
        public List<CitaResumenDto> getCitas() { return citas; }
        public void setCitas(List<CitaResumenDto> c) { this.citas = c; }
        public int getTotalCitas() { return totalCitas; }
        public void setTotalCitas(int t) { this.totalCitas = t; }
        public int getCitasPendientes() { return citasPendientes; }
        public void setCitasPendientes(int c) { this.citasPendientes = c; }
        public int getCitasCompletadas() { return citasCompletadas; }
        public void setCitasCompletadas(int c) { this.citasCompletadas = c; }
        public int getCitasCanceladas() { return citasCanceladas; }
        public void setCitasCanceladas(int c) { this.citasCanceladas = c; }
    }
}
