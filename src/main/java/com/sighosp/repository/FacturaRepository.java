package com.sighosp.repository;

import com.sighosp.entity.Factura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repositorio de Facturas – SIGHOSP Sprint 5.
 * F-32: Facturación del episodio
 */
@Repository
public interface FacturaRepository extends JpaRepository<Factura, Long> {

    List<Factura> findByPacienteIdOrderByFechaEmisionDesc(Long pacienteId);

    Optional<Factura> findByHistoriaClinicaId(Long historiaClinicaId);

    Optional<Factura> findByCitaId(Long citaId);

    Optional<Factura> findByNumeroFactura(String numeroFactura);

    @Query("SELECT COUNT(f) FROM Factura f WHERE f.fechaEmision >= :inicio AND f.fechaEmision <= :fin")
    long countByPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    @Query("SELECT COALESCE(SUM(f.total),0) FROM Factura f WHERE f.fechaEmision >= :inicio AND f.fechaEmision <= :fin AND f.estado <> 'ANULADA'")
    java.math.BigDecimal sumTotalByPeriodo(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);
}
