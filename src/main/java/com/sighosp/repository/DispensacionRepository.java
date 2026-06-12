package com.sighosp.repository;

import com.sighosp.entity.Dispensacion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DispensacionRepository extends JpaRepository<Dispensacion, Long> {
    List<Dispensacion> findByPacienteIdOrderByFechaDispensacionDesc(Long pacienteId);
    List<Dispensacion> findByPrescripcionId(Long prescripcionId);
}
