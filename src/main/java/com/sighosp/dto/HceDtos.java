package com.sighosp.dto;

import jakarta.validation.constraints.*;
import java.util.List;

/**
 * DTOs del módulo HCE y Prescripción – SIGHOSP Sprint 3.
 * Sin Lombok para máxima compatibilidad.
 */
public class HceDtos {

    // ================================================
    // F-17 REQUEST: Nueva consulta médica
    // ================================================
    public static class NuevaConsultaRequest {
        @NotNull(message = "El ID del paciente es obligatorio")
        private Long pacienteId;

        private Long citaId; // opcional

        @NotBlank(message = "El motivo de consulta es obligatorio")
        @Size(min = 5, max = 500)
        private String motivoConsulta;

        @Size(max = 2000)
        private String anamnesis;

        @Size(max = 2000)
        private String examenFisico;

        @Size(max = 2000)
        private String planTratamiento;

        @Size(max = 1000)
        private String observaciones;

        // F-18: CIE-10
        @Size(max = 10)
        private String cie10Codigo;

        @Size(max = 300)
        private String cie10Descripcion;

        private String tipoDiagnostico = "PRINCIPAL";

        public Long getPacienteId() { return pacienteId; }
        public void setPacienteId(Long v) { this.pacienteId = v; }
        public Long getCitaId() { return citaId; }
        public void setCitaId(Long v) { this.citaId = v; }
        public String getMotivoConsulta() { return motivoConsulta; }
        public void setMotivoConsulta(String v) { this.motivoConsulta = v; }
        public String getAnamnesis() { return anamnesis; }
        public void setAnamnesis(String v) { this.anamnesis = v; }
        public String getExamenFisico() { return examenFisico; }
        public void setExamenFisico(String v) { this.examenFisico = v; }
        public String getPlanTratamiento() { return planTratamiento; }
        public void setPlanTratamiento(String v) { this.planTratamiento = v; }
        public String getObservaciones() { return observaciones; }
        public void setObservaciones(String v) { this.observaciones = v; }
        public String getCie10Codigo() { return cie10Codigo; }
        public void setCie10Codigo(String v) { this.cie10Codigo = v; }
        public String getCie10Descripcion() { return cie10Descripcion; }
        public void setCie10Descripcion(String v) { this.cie10Descripcion = v; }
        public String getTipoDiagnostico() { return tipoDiagnostico; }
        public void setTipoDiagnostico(String v) { this.tipoDiagnostico = v; }
    }

    // ================================================
    // F-19 REQUEST: Signos vitales
    // ================================================
    public static class SignosVitalesRequest {
        @NotNull(message = "El ID del episodio HCE es obligatorio")
        private Long historiaClinicaId;

        private Double temperatura;
        private Integer presionSistolica;
        private Integer presionDiastolica;
        private Integer frecuenciaCardiaca;
        private Integer saturacionOxigeno;
        private Integer frecuenciaRespiratoria;
        private Double pesoKg;
        private Double tallaCm;
        private Integer glucemia;

        public Long getHistoriaClinicaId() { return historiaClinicaId; }
        public void setHistoriaClinicaId(Long v) { this.historiaClinicaId = v; }
        public Double getTemperatura() { return temperatura; }
        public void setTemperatura(Double v) { this.temperatura = v; }
        public Integer getPresionSistolica() { return presionSistolica; }
        public void setPresionSistolica(Integer v) { this.presionSistolica = v; }
        public Integer getPresionDiastolica() { return presionDiastolica; }
        public void setPresionDiastolica(Integer v) { this.presionDiastolica = v; }
        public Integer getFrecuenciaCardiaca() { return frecuenciaCardiaca; }
        public void setFrecuenciaCardiaca(Integer v) { this.frecuenciaCardiaca = v; }
        public Integer getSaturacionOxigeno() { return saturacionOxigeno; }
        public void setSaturacionOxigeno(Integer v) { this.saturacionOxigeno = v; }
        public Integer getFrecuenciaRespiratoria() { return frecuenciaRespiratoria; }
        public void setFrecuenciaRespiratoria(Integer v) { this.frecuenciaRespiratoria = v; }
        public Double getPesoKg() { return pesoKg; }
        public void setPesoKg(Double v) { this.pesoKg = v; }
        public Double getTallaCm() { return tallaCm; }
        public void setTallaCm(Double v) { this.tallaCm = v; }
        public Integer getGlucemia() { return glucemia; }
        public void setGlucemia(Integer v) { this.glucemia = v; }
    }

    // ================================================
    // F-20 REQUEST: Prescripción médica
    // ================================================
    public static class PrescripcionRequest {
        @NotNull
        private Long historiaClinicaId;

        @NotNull
        private Long pacienteId;

        private String diagnosticoReferencia;
        private String observacionesGenerales;

        @NotNull @Size(min = 1)
        private List<LineaMedicamentoRequest> medicamentos;

        public Long getHistoriaClinicaId() { return historiaClinicaId; }
        public void setHistoriaClinicaId(Long v) { this.historiaClinicaId = v; }
        public Long getPacienteId() { return pacienteId; }
        public void setPacienteId(Long v) { this.pacienteId = v; }
        public String getDiagnosticoReferencia() { return diagnosticoReferencia; }
        public void setDiagnosticoReferencia(String v) { this.diagnosticoReferencia = v; }
        public String getObservacionesGenerales() { return observacionesGenerales; }
        public void setObservacionesGenerales(String v) { this.observacionesGenerales = v; }
        public List<LineaMedicamentoRequest> getMedicamentos() { return medicamentos; }
        public void setMedicamentos(List<LineaMedicamentoRequest> v) { this.medicamentos = v; }
    }

    public static class LineaMedicamentoRequest {
        @NotBlank private String nombreMedicamento;
        private String concentracion;
        private String formaFarmaceutica;
        @NotBlank private String dosis;
        private String viaAdministracion = "Oral";
        @NotBlank private String frecuencia;
        @NotBlank private String duracion;
        private String indicacionesEspeciales;
        private Integer cantidadDispensar;

        public String getNombreMedicamento() { return nombreMedicamento; }
        public void setNombreMedicamento(String v) { this.nombreMedicamento = v; }
        public String getConcentracion() { return concentracion; }
        public void setConcentracion(String v) { this.concentracion = v; }
        public String getFormaFarmaceutica() { return formaFarmaceutica; }
        public void setFormaFarmaceutica(String v) { this.formaFarmaceutica = v; }
        public String getDosis() { return dosis; }
        public void setDosis(String v) { this.dosis = v; }
        public String getViaAdministracion() { return viaAdministracion; }
        public void setViaAdministracion(String v) { this.viaAdministracion = v; }
        public String getFrecuencia() { return frecuencia; }
        public void setFrecuencia(String v) { this.frecuencia = v; }
        public String getDuracion() { return duracion; }
        public void setDuracion(String v) { this.duracion = v; }
        public String getIndicacionesEspeciales() { return indicacionesEspeciales; }
        public void setIndicacionesEspeciales(String v) { this.indicacionesEspeciales = v; }
        public Integer getCantidadDispensar() { return cantidadDispensar; }
        public void setCantidadDispensar(Integer v) { this.cantidadDispensar = v; }
    }

    // ================================================
    // RESPONSE: Episodio HCE resumido
    // ================================================
    public static class EpisodioDto {
        private Long id;
        private String fechaConsulta;
        private String nombreMedico;
        private String especialidadMedico;
        private String motivoConsulta;
        private String cie10Codigo;
        private String cie10Descripcion;
        private String tipoDiagnostico;
        private String estado;
        private String anamnesis;
        private String examenFisico;
        private String planTratamiento;
        private String observaciones;
        private SignosVitalesDto ultimosSignosVitales;
        private List<PrescripcionDto> prescripciones;

        public Long getId() { return id; }
        public void setId(Long v) { this.id = v; }
        public String getFechaConsulta() { return fechaConsulta; }
        public void setFechaConsulta(String v) { this.fechaConsulta = v; }
        public String getNombreMedico() { return nombreMedico; }
        public void setNombreMedico(String v) { this.nombreMedico = v; }
        public String getEspecialidadMedico() { return especialidadMedico; }
        public void setEspecialidadMedico(String v) { this.especialidadMedico = v; }
        public String getMotivoConsulta() { return motivoConsulta; }
        public void setMotivoConsulta(String v) { this.motivoConsulta = v; }
        public String getCie10Codigo() { return cie10Codigo; }
        public void setCie10Codigo(String v) { this.cie10Codigo = v; }
        public String getCie10Descripcion() { return cie10Descripcion; }
        public void setCie10Descripcion(String v) { this.cie10Descripcion = v; }
        public String getTipoDiagnostico() { return tipoDiagnostico; }
        public void setTipoDiagnostico(String v) { this.tipoDiagnostico = v; }
        public String getEstado() { return estado; }
        public void setEstado(String v) { this.estado = v; }
        public String getAnamnesis() { return anamnesis; }
        public void setAnamnesis(String v) { this.anamnesis = v; }
        public String getExamenFisico() { return examenFisico; }
        public void setExamenFisico(String v) { this.examenFisico = v; }
        public String getPlanTratamiento() { return planTratamiento; }
        public void setPlanTratamiento(String v) { this.planTratamiento = v; }
        public String getObservaciones() { return observaciones; }
        public void setObservaciones(String v) { this.observaciones = v; }
        public SignosVitalesDto getUltimosSignosVitales() { return ultimosSignosVitales; }
        public void setUltimosSignosVitales(SignosVitalesDto v) { this.ultimosSignosVitales = v; }
        public List<PrescripcionDto> getPrescripciones() { return prescripciones; }
        public void setPrescripciones(List<PrescripcionDto> v) { this.prescripciones = v; }
    }

    // ================================================
    // RESPONSE: Signos vitales
    // ================================================
    public static class SignosVitalesDto {
        private Long id;
        private String fechaRegistro;
        private String registradoPor;
        private Double temperatura;
        private Integer presionSistolica;
        private Integer presionDiastolica;
        private Integer frecuenciaCardiaca;
        private Integer saturacionOxigeno;
        private Integer frecuenciaRespiratoria;
        private Double pesoKg;
        private Double tallaCm;
        private Integer glucemia;
        private String estadoGeneral;
        // Semáforo por campo
        private String estadoTemperatura;
        private String estadoPresion;
        private String estadoFrecuenciaCardiaca;
        private String estadoSaturacion;
        private String estadoGlucemia;

        public Long getId() { return id; }
        public void setId(Long v) { this.id = v; }
        public String getFechaRegistro() { return fechaRegistro; }
        public void setFechaRegistro(String v) { this.fechaRegistro = v; }
        public String getRegistradoPor() { return registradoPor; }
        public void setRegistradoPor(String v) { this.registradoPor = v; }
        public Double getTemperatura() { return temperatura; }
        public void setTemperatura(Double v) { this.temperatura = v; }
        public Integer getPresionSistolica() { return presionSistolica; }
        public void setPresionSistolica(Integer v) { this.presionSistolica = v; }
        public Integer getPresionDiastolica() { return presionDiastolica; }
        public void setPresionDiastolica(Integer v) { this.presionDiastolica = v; }
        public Integer getFrecuenciaCardiaca() { return frecuenciaCardiaca; }
        public void setFrecuenciaCardiaca(Integer v) { this.frecuenciaCardiaca = v; }
        public Integer getSaturacionOxigeno() { return saturacionOxigeno; }
        public void setSaturacionOxigeno(Integer v) { this.saturacionOxigeno = v; }
        public Integer getFrecuenciaRespiratoria() { return frecuenciaRespiratoria; }
        public void setFrecuenciaRespiratoria(Integer v) { this.frecuenciaRespiratoria = v; }
        public Double getPesoKg() { return pesoKg; }
        public void setPesoKg(Double v) { this.pesoKg = v; }
        public Double getTallaCm() { return tallaCm; }
        public void setTallaCm(Double v) { this.tallaCm = v; }
        public Integer getGlucemia() { return glucemia; }
        public void setGlucemia(Integer v) { this.glucemia = v; }
        public String getEstadoGeneral() { return estadoGeneral; }
        public void setEstadoGeneral(String v) { this.estadoGeneral = v; }
        public String getEstadoTemperatura() { return estadoTemperatura; }
        public void setEstadoTemperatura(String v) { this.estadoTemperatura = v; }
        public String getEstadoPresion() { return estadoPresion; }
        public void setEstadoPresion(String v) { this.estadoPresion = v; }
        public String getEstadoFrecuenciaCardiaca() { return estadoFrecuenciaCardiaca; }
        public void setEstadoFrecuenciaCardiaca(String v) { this.estadoFrecuenciaCardiaca = v; }
        public String getEstadoSaturacion() { return estadoSaturacion; }
        public void setEstadoSaturacion(String v) { this.estadoSaturacion = v; }
        public String getEstadoGlucemia() { return estadoGlucemia; }
        public void setEstadoGlucemia(String v) { this.estadoGlucemia = v; }
    }

    // ================================================
    // RESPONSE: Prescripción
    // ================================================
    public static class PrescripcionDto {
        private Long id;
        private String codigoPrescripcion;
        private String fechaEmision;
        private String nombreMedico;
        private String nombrePaciente;
        private String diagnosticoReferencia;
        private String estado;
        private String observacionesGenerales;
        private List<LineaMedicamentoDto> medicamentos;

        public Long getId() { return id; }
        public void setId(Long v) { this.id = v; }
        public String getCodigoPrescripcion() { return codigoPrescripcion; }
        public void setCodigoPrescripcion(String v) { this.codigoPrescripcion = v; }
        public String getFechaEmision() { return fechaEmision; }
        public void setFechaEmision(String v) { this.fechaEmision = v; }
        public String getNombreMedico() { return nombreMedico; }
        public void setNombreMedico(String v) { this.nombreMedico = v; }
        public String getNombrePaciente() { return nombrePaciente; }
        public void setNombrePaciente(String v) { this.nombrePaciente = v; }
        public String getDiagnosticoReferencia() { return diagnosticoReferencia; }
        public void setDiagnosticoReferencia(String v) { this.diagnosticoReferencia = v; }
        public String getEstado() { return estado; }
        public void setEstado(String v) { this.estado = v; }
        public String getObservacionesGenerales() { return observacionesGenerales; }
        public void setObservacionesGenerales(String v) { this.observacionesGenerales = v; }
        public List<LineaMedicamentoDto> getMedicamentos() { return medicamentos; }
        public void setMedicamentos(List<LineaMedicamentoDto> v) { this.medicamentos = v; }
    }

    public static class LineaMedicamentoDto {
        private Long id;
        private String nombreMedicamento;
        private String concentracion;
        private String formaFarmaceutica;
        private String dosis;
        private String viaAdministracion;
        private String frecuencia;
        private String duracion;
        private String indicacionesEspeciales;
        private Integer cantidadDispensar;

        public Long getId() { return id; }
        public void setId(Long v) { this.id = v; }
        public String getNombreMedicamento() { return nombreMedicamento; }
        public void setNombreMedicamento(String v) { this.nombreMedicamento = v; }
        public String getConcentracion() { return concentracion; }
        public void setConcentracion(String v) { this.concentracion = v; }
        public String getFormaFarmaceutica() { return formaFarmaceutica; }
        public void setFormaFarmaceutica(String v) { this.formaFarmaceutica = v; }
        public String getDosis() { return dosis; }
        public void setDosis(String v) { this.dosis = v; }
        public String getViaAdministracion() { return viaAdministracion; }
        public void setViaAdministracion(String v) { this.viaAdministracion = v; }
        public String getFrecuencia() { return frecuencia; }
        public void setFrecuencia(String v) { this.frecuencia = v; }
        public String getDuracion() { return duracion; }
        public void setDuracion(String v) { this.duracion = v; }
        public String getIndicacionesEspeciales() { return indicacionesEspeciales; }
        public void setIndicacionesEspeciales(String v) { this.indicacionesEspeciales = v; }
        public Integer getCantidadDispensar() { return cantidadDispensar; }
        public void setCantidadDispensar(Integer v) { this.cantidadDispensar = v; }
    }

    // ================================================
    // RESPONSE: CIE-10 search result (F-18)
    // ================================================
    public static class Cie10Dto {
        private String codigo;
        private String descripcion;
        private String categoria;

        public Cie10Dto(String codigo, String descripcion, String categoria) {
            this.codigo = codigo;
            this.descripcion = descripcion;
            this.categoria = categoria;
        }

        public String getCodigo() { return codigo; }
        public String getDescripcion() { return descripcion; }
        public String getCategoria() { return categoria; }
    }

    // ================================================
    // RESPONSE: HCE resumida paciente (F-22)
    // ================================================
    public static class HceResumidaDto {
        private String nombrePaciente;
        private String fechaNacimiento;
        private String tipoDocumento;
        private String numeroDocumento;
        private List<EpisodioDto> ultimasConsultas;
        private List<String> diagnosticosActivos;
        private List<String> medicamentosActivos;
        private List<AlertaClinicaDto> alertas;
        private int totalConsultas;

        public String getNombrePaciente() { return nombrePaciente; }
        public void setNombrePaciente(String v) { this.nombrePaciente = v; }
        public String getFechaNacimiento() { return fechaNacimiento; }
        public void setFechaNacimiento(String v) { this.fechaNacimiento = v; }
        public String getTipoDocumento() { return tipoDocumento; }
        public void setTipoDocumento(String v) { this.tipoDocumento = v; }
        public String getNumeroDocumento() { return numeroDocumento; }
        public void setNumeroDocumento(String v) { this.numeroDocumento = v; }
        public List<EpisodioDto> getUltimasConsultas() { return ultimasConsultas; }
        public void setUltimasConsultas(List<EpisodioDto> v) { this.ultimasConsultas = v; }
        public List<String> getDiagnosticosActivos() { return diagnosticosActivos; }
        public void setDiagnosticosActivos(List<String> v) { this.diagnosticosActivos = v; }
        public List<String> getMedicamentosActivos() { return medicamentosActivos; }
        public void setMedicamentosActivos(List<String> v) { this.medicamentosActivos = v; }
        public List<AlertaClinicaDto> getAlertas() { return alertas; }
        public void setAlertas(List<AlertaClinicaDto> v) { this.alertas = v; }
        public int getTotalConsultas() { return totalConsultas; }
        public void setTotalConsultas(int v) { this.totalConsultas = v; }
    }

    // ================================================
    // RESPONSE: Alerta clínica (F-23)
    // ================================================
    public static class AlertaClinicaDto {
        private String tipo;
        private String descripcion;
        private String severidad;
        private String fecha;

        public AlertaClinicaDto(String tipo, String descripcion, String severidad, String fecha) {
            this.tipo = tipo; this.descripcion = descripcion;
            this.severidad = severidad; this.fecha = fecha;
        }

        public String getTipo() { return tipo; }
        public String getDescripcion() { return descripcion; }
        public String getSeveridad() { return severidad; }
        public String getFecha() { return fecha; }
    }
}
