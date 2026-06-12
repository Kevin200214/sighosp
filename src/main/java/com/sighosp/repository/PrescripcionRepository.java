package com.sighosp.repository;

import com.sighosp.entity.Prescripcion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio Prescripción – Sprint 3 F-20 F-21
 */
@Repository
public interface PrescripcionRepository extends JpaRepository<Prescripcion, Long> {

    /** Prescripciones activas de un paciente */
    List<Prescripcion> findByPacienteIdAndEstadoOrderByFechaEmisionDesc(
            Long pacienteId, Prescripcion.EstadoPrescripcion estado);

    /** Todas las prescripciones de un paciente */
    List<Prescripcion> findByPacienteIdOrderByFechaEmisionDesc(Long pacienteId);

    /** Prescripciones de un episodio HCE */
    List<Prescripcion> findByHistoriaClinicaId(Long hceId);

    /** Buscar por código (para farmacia) */
    Optional<Prescripcion> findByCodigoPrescripcion(String codigo);
}
