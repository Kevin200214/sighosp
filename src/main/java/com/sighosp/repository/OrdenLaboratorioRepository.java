package com.sighosp.repository;

import com.sighosp.entity.OrdenLaboratorio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface OrdenLaboratorioRepository extends JpaRepository<OrdenLaboratorio, Long> {
    List<OrdenLaboratorio> findByPacienteIdOrderByFechaSolicitudDesc(Long pacienteId);
    List<OrdenLaboratorio> findByMedicoIdOrderByFechaSolicitudDesc(Long medicoId);
    List<OrdenLaboratorio> findByHistoriaClinicaIdOrderByFechaSolicitudDesc(Long hceId);
}
