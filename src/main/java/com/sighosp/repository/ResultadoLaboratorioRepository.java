package com.sighosp.repository;

import com.sighosp.entity.ResultadoLaboratorio;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ResultadoLaboratorioRepository extends JpaRepository<ResultadoLaboratorio, Long> {
    List<ResultadoLaboratorio> findByOrdenId(Long ordenId);
    List<ResultadoLaboratorio> findByOrdenPacienteIdOrderByFechaRegistroDesc(Long pacienteId);
}
