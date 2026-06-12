package com.sighosp.dto;

import com.sighosp.entity.MedicamentoInventario;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class FarmaciaDtos {

    // ---- Requests ----

    public record CrearMedicamentoRequest(
        @NotBlank String nombreMedicamento,
        String codigoAtc,
        String formaFarmaceutica,
        String concentracion,
        @NotNull Integer stockDisponible,
        Integer stockMinimo,
        LocalDate fechaVencimiento
    ) {}

    public record DispensarRequest(
        @NotNull Long prescripcionId,
        @NotNull Long medicamentoId,
        @NotNull Long pacienteId,
        @NotNull Integer cantidadDispensada,
        String observaciones
    ) {}

    public record ActualizarStockRequest(
        @NotNull Long medicamentoId,
        @NotNull Integer nuevoStock
    ) {}

    // ---- Responses ----

    public record MedicamentoResumen(
        Long id,
        String nombreMedicamento,
        String codigoAtc,
        String formaFarmaceutica,
        String concentracion,
        Integer stockDisponible,
        Integer stockMinimo,
        LocalDate fechaVencimiento,
        MedicamentoInventario.EstadoMedicamento estado,
        boolean bajStock
    ) {}

    public record DispensacionResumen(
        Long id,
        String prescripcionCodigo,
        String medicamentoNombre,
        String pacienteNombre,
        String farmaceuticoNombre,
        Integer cantidadDispensada,
        LocalDateTime fechaDispensacion
    ) {}
}
