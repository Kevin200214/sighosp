package com.sighosp.dto;

import java.util.List;

/**
 * DTOs para los Dashboards del Sprint 1.
 * Sin Lombok – getters y setters manuales para máxima compatibilidad con cualquier IDE.
 */
public class DashboardDtos {

    public static class ProximaCitaDto {
        private String fecha;
        private String hora;
        private String medico;
        private String especialidad;
        private String modalidad;
        private String estado;

        public String getFecha() { return fecha; }
        public void setFecha(String fecha) { this.fecha = fecha; }
        public String getHora() { return hora; }
        public void setHora(String hora) { this.hora = hora; }
        public String getMedico() { return medico; }
        public void setMedico(String medico) { this.medico = medico; }
        public String getEspecialidad() { return especialidad; }
        public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }
        public String getModalidad() { return modalidad; }
        public void setModalidad(String modalidad) { this.modalidad = modalidad; }
        public String getEstado() { return estado; }
        public void setEstado(String estado) { this.estado = estado; }
    }

    public static class ResultadoLaboratorioDto {
        private String examen;
        private String fecha;
        private String resultado;
        private String estado;

        public String getExamen() { return examen; }
        public void setExamen(String examen) { this.examen = examen; }
        public String getFecha() { return fecha; }
        public void setFecha(String fecha) { this.fecha = fecha; }
        public String getResultado() { return resultado; }
        public void setResultado(String resultado) { this.resultado = resultado; }
        public String getEstado() { return estado; }
        public void setEstado(String estado) { this.estado = estado; }
    }

    public static class MedicamentoActivoDto {
        private String nombre;
        private String dosis;
        private String frecuencia;
        private String hasta;

        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public String getDosis() { return dosis; }
        public void setDosis(String dosis) { this.dosis = dosis; }
        public String getFrecuencia() { return frecuencia; }
        public void setFrecuencia(String frecuencia) { this.frecuencia = frecuencia; }
        public String getHasta() { return hasta; }
        public void setHasta(String hasta) { this.hasta = hasta; }
    }

    public static class DashboardPacienteDto {
        private String nombrePaciente;
        private String avatarUrl;
        private ProximaCitaDto proximaCita;
        private ResultadoLaboratorioDto ultimoResultado;
        private List<MedicamentoActivoDto> medicamentosActivos;
        private List<ModuloMenuDto> modulosMenu;

        public String getNombrePaciente() { return nombrePaciente; }
        public void setNombrePaciente(String nombrePaciente) { this.nombrePaciente = nombrePaciente; }
        public String getAvatarUrl() { return avatarUrl; }
        public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
        public ProximaCitaDto getProximaCita() { return proximaCita; }
        public void setProximaCita(ProximaCitaDto proximaCita) { this.proximaCita = proximaCita; }
        public ResultadoLaboratorioDto getUltimoResultado() { return ultimoResultado; }
        public void setUltimoResultado(ResultadoLaboratorioDto ultimoResultado) { this.ultimoResultado = ultimoResultado; }
        public List<MedicamentoActivoDto> getMedicamentosActivos() { return medicamentosActivos; }
        public void setMedicamentosActivos(List<MedicamentoActivoDto> medicamentosActivos) { this.medicamentosActivos = medicamentosActivos; }
        public List<ModuloMenuDto> getModulosMenu() { return modulosMenu; }
        public void setModulosMenu(List<ModuloMenuDto> modulosMenu) { this.modulosMenu = modulosMenu; }
    }

    public static class CitaDiaDto {
        private Long id;
        private String hora;
        private String paciente;
        private String motivoConsulta;
        private String modalidad;
        private String estado;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getHora() { return hora; }
        public void setHora(String hora) { this.hora = hora; }
        public String getPaciente() { return paciente; }
        public void setPaciente(String paciente) { this.paciente = paciente; }
        public String getMotivoConsulta() { return motivoConsulta; }
        public void setMotivoConsulta(String motivoConsulta) { this.motivoConsulta = motivoConsulta; }
        public String getModalidad() { return modalidad; }
        public void setModalidad(String modalidad) { this.modalidad = modalidad; }
        public String getEstado() { return estado; }
        public void setEstado(String estado) { this.estado = estado; }
    }

    public static class AlertaClinicaDto {
        private String tipo;
        private String paciente;
        private String descripcion;
        private String severidad;
        private String hora;

        public String getTipo() { return tipo; }
        public void setTipo(String tipo) { this.tipo = tipo; }
        public String getPaciente() { return paciente; }
        public void setPaciente(String paciente) { this.paciente = paciente; }
        public String getDescripcion() { return descripcion; }
        public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
        public String getSeveridad() { return severidad; }
        public void setSeveridad(String severidad) { this.severidad = severidad; }
        public String getHora() { return hora; }
        public void setHora(String hora) { this.hora = hora; }
    }

    public static class PacienteEsperaDto {
        private Long id;
        private String nombre;
        private String tiempoEspera;
        private String motivoConsulta;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public String getTiempoEspera() { return tiempoEspera; }
        public void setTiempoEspera(String tiempoEspera) { this.tiempoEspera = tiempoEspera; }
        public String getMotivoConsulta() { return motivoConsulta; }
        public void setMotivoConsulta(String motivoConsulta) { this.motivoConsulta = motivoConsulta; }
    }

    public static class DashboardMedicoDto {
        private String nombreMedico;
        private String especialidad;
        private String avatarUrl;
        private List<CitaDiaDto> citasDelDia;
        private int totalCitasHoy;
        private int citasCompletadas;
        private int citasPendientes;
        private List<AlertaClinicaDto> alertasClinicas;
        private List<PacienteEsperaDto> pacientesEnEspera;
        private List<ModuloMenuDto> modulosMenu;

        public String getNombreMedico() { return nombreMedico; }
        public void setNombreMedico(String nombreMedico) { this.nombreMedico = nombreMedico; }
        public String getEspecialidad() { return especialidad; }
        public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }
        public String getAvatarUrl() { return avatarUrl; }
        public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
        public List<CitaDiaDto> getCitasDelDia() { return citasDelDia; }
        public void setCitasDelDia(List<CitaDiaDto> citasDelDia) { this.citasDelDia = citasDelDia; }
        public int getTotalCitasHoy() { return totalCitasHoy; }
        public void setTotalCitasHoy(int totalCitasHoy) { this.totalCitasHoy = totalCitasHoy; }
        public int getCitasCompletadas() { return citasCompletadas; }
        public void setCitasCompletadas(int citasCompletadas) { this.citasCompletadas = citasCompletadas; }
        public int getCitasPendientes() { return citasPendientes; }
        public void setCitasPendientes(int citasPendientes) { this.citasPendientes = citasPendientes; }
        public List<AlertaClinicaDto> getAlertasClinicas() { return alertasClinicas; }
        public void setAlertasClinicas(List<AlertaClinicaDto> alertasClinicas) { this.alertasClinicas = alertasClinicas; }
        public List<PacienteEsperaDto> getPacientesEnEspera() { return pacientesEnEspera; }
        public void setPacientesEnEspera(List<PacienteEsperaDto> pacientesEnEspera) { this.pacientesEnEspera = pacientesEnEspera; }
        public List<ModuloMenuDto> getModulosMenu() { return modulosMenu; }
        public void setModulosMenu(List<ModuloMenuDto> modulosMenu) { this.modulosMenu = modulosMenu; }
    }

    public static class ModuloMenuDto {
        private String nombre;
        private String icono;
        private String ruta;
        private boolean activo;
        private boolean disponible;

        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public String getIcono() { return icono; }
        public void setIcono(String icono) { this.icono = icono; }
        public String getRuta() { return ruta; }
        public void setRuta(String ruta) { this.ruta = ruta; }
        public boolean isActivo() { return activo; }
        public void setActivo(boolean activo) { this.activo = activo; }
        public boolean isDisponible() { return disponible; }
        public void setDisponible(boolean disponible) { this.disponible = disponible; }
    }
}
