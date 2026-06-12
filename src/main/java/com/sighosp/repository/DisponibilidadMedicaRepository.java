package com.sighosp.repository;

import com.sighosp.entity.DisponibilidadMedica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.util.List;

@Repository
public interface DisponibilidadMedicaRepository extends JpaRepository<DisponibilidadMedica, Long> {

    List<DisponibilidadMedica> findByMedicoIdAndDiaSemanaAndActivoTrue(Long medicoId, DayOfWeek diaSemana);

    List<DisponibilidadMedica> findByMedicoIdOrderByDiaSemanaAscHoraInicioAsc(Long medicoId);

    @Transactional
    void deleteByMedicoIdAndDiaSemana(Long medicoId, DayOfWeek diaSemana);

    boolean existsByMedicoIdAndDiaSemanaAndActivoTrue(Long medicoId, DayOfWeek diaSemana);
}
