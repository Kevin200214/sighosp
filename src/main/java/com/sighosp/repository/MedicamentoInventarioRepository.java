package com.sighosp.repository;

import com.sighosp.entity.MedicamentoInventario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MedicamentoInventarioRepository extends JpaRepository<MedicamentoInventario, Long> {
    List<MedicamentoInventario> findByNombreMedicamentoContainingIgnoreCase(String nombre);
    Optional<MedicamentoInventario> findByCodigoAtc(String codigoAtc);
}
