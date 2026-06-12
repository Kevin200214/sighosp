package com.sighosp.repository;

import com.sighosp.entity.Especialidad;
import com.sighosp.entity.PerfilMedico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PerfilMedicoRepository extends JpaRepository<PerfilMedico, Long> {

    Optional<PerfilMedico> findByUsuarioId(Long usuarioId);

    @Query("SELECT pm FROM PerfilMedico pm JOIN pm.usuario u " +
           "WHERE pm.especialidad = :esp AND u.activo = true")
    List<PerfilMedico> findByEspecialidad(@Param("esp") Especialidad especialidad);

    @Query("SELECT pm FROM PerfilMedico pm JOIN pm.usuario u WHERE u.activo = true ORDER BY pm.especialidad, u.nombreCompleto")
    List<PerfilMedico> findAllActivos();
}
