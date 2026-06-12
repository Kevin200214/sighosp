package com.sighosp.repository;

import com.sighosp.entity.HistoriaClinica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio HCE – Sprint 3.
 * F-16: Abrir HCE del paciente
 * F-22: HCE resumida para el paciente (solo lectura)
 */
@Repository
public interface HistoriaClinicaRepository extends JpaRepository<HistoriaClinica, Long> {

    /** Todos los episodios de un paciente, más recientes primero */
    List<HistoriaClinica> findByPacienteIdOrderByFechaConsultaDesc(Long pacienteId);

    /** Episodios de un paciente atendidos por un médico específico */
    List<HistoriaClinica> findByPacienteIdAndMedicoIdOrderByFechaConsultaDesc(
            Long pacienteId, Long medicoId);

    /** Episodio asociado a una cita */
    Optional<HistoriaClinica> findByCitaId(Long citaId);

    /** Últimas N consultas de un paciente (para dashboard) */
    @Query("SELECT h FROM HistoriaClinica h WHERE h.paciente.id = :pid " +
           "ORDER BY h.fechaConsulta DESC")
    List<HistoriaClinica> findUltimasConsultas(@Param("pid") Long pacienteId);

    /** Buscar por código CIE-10 en el historial del paciente */
    @Query("SELECT h FROM HistoriaClinica h WHERE h.paciente.id = :pid " +
           "AND UPPER(h.cie10Codigo) LIKE UPPER(CONCAT('%',:q,'%')) " +
           "ORDER BY h.fechaConsulta DESC")
    List<HistoriaClinica> buscarPorCie10(@Param("pid") Long pacienteId, @Param("q") String query);

    /**
     * Sprint 5 – F-32: Carga la HCE con prescripciones y líneas de medicamento
     * en un solo JOIN FETCH para evitar LazyInitializationException durante la
     * generación de factura (que ocurre fuera del contexto de persistencia original).
     */
    @Query("SELECT DISTINCT h FROM HistoriaClinica h " +
           "LEFT JOIN FETCH h.prescripciones p " +
           "LEFT JOIN FETCH p.medicamentos " +
           "WHERE h.id = :id")
    Optional<HistoriaClinica> findByIdConPrescripciones(@Param("id") Long id);
}
