package com.sighosp.repository;

import com.sighosp.entity.SignosVitales;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio Signos Vitales – Sprint 3 F-19
 */
@Repository
public interface SignosVitalesRepository extends JpaRepository<SignosVitales, Long> {

    List<SignosVitales> findByHistoriaClinicaIdOrderByFechaRegistroDesc(Long hceId);

    /** Último registro de signos vitales de un episodio */
    Optional<SignosVitales> findFirstByHistoriaClinicaIdOrderByFechaRegistroDesc(Long hceId);

    /** Todos los signos vitales de un paciente para su historial */
    List<SignosVitales> findByHistoriaClinicaPacienteIdOrderByFechaRegistroDesc(Long pacienteId);
}
