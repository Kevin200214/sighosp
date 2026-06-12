package com.sighosp.repository;

import com.sighosp.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CitaRepository extends JpaRepository<Cita, Long> {

    List<Cita> findByPacienteIdOrderByFechaCitaDescHoraInicioDesc(Long pacienteId);

    List<Cita> findByMedicoIdAndFechaCitaBetweenOrderByFechaCitaAscHoraInicioAsc(
            Long medicoId, LocalDate desde, LocalDate hasta);

    List<Cita> findByMedicoIdAndFechaCitaOrderByHoraInicioAsc(Long medicoId, LocalDate fecha);

    @Query("SELECT COUNT(c) > 0 FROM Cita c WHERE c.medico.id = :medicoId " +
           "AND c.fechaCita = :fecha AND c.horaInicio = :hora " +
           "AND c.estado NOT IN ('CANCELADA', 'NO_ASISTIO')")
    boolean existeSlotOcupado(@Param("medicoId") Long medicoId,
                               @Param("fecha") LocalDate fecha,
                               @Param("hora") LocalTime hora);

    @Query("SELECT c FROM Cita c WHERE c.paciente.id = :pacienteId " +
           "AND c.fechaCita >= :hoy AND c.estado NOT IN ('CANCELADA', 'NO_ASISTIO') " +
           "ORDER BY c.fechaCita ASC, c.horaInicio ASC")
    List<Cita> findProximasCitasPaciente(@Param("pacienteId") Long pacienteId,
                                          @Param("hoy") LocalDate hoy);

    Optional<Cita> findByCodigoConfirmacion(String codigo);

    long countByMedicoIdAndFechaCita(Long medicoId, LocalDate fecha);

    /** F-33 Sprint 5 – Total de citas en una fecha (todos los médicos) */
    long countByFechaCita(LocalDate fecha);

    /** F-33 Sprint 5 – Citas canceladas en un período */
    @Query("SELECT COUNT(c) FROM Cita c WHERE c.estado = 'CANCELADA' " +
           "AND c.fechaCita >= :desde AND c.fechaCita <= :hasta")
    long countCanceladasEnPeriodo(@Param("desde") LocalDate desde,
                                   @Param("hasta") LocalDate hasta);
}
