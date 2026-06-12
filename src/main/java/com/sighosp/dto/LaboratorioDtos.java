package com.sighosp.dto;

import com.sighosp.entity.OrdenLaboratorio;
import com.sighosp.entity.ResultadoLaboratorio;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

public class LaboratorioDtos {

    // ---- Requests ----

    public record CrearOrdenRequest(
        @NotNull Long historiaClinicaId,
        @NotNull Long pacienteId,
        String indicaciones,
        @NotNull List<LineaOrdenRequest> examenes
    ) {}

    public record LineaOrdenRequest(
        @NotBlank String loincCodigo,
        @NotBlank String nombreExamen
    ) {}

    public record RegistrarResultadoRequest(
        @NotNull Long ordenId,
        @NotNull Long resultadoId,
        @NotBlank String valorResultado,
        String unidadMedida,
        String rangoReferencia,
        @NotNull ResultadoLaboratorio.EstadoResultado estadoResultado,
        String observaciones
    ) {}

    // ---- Responses ----

    public record OrdenResumen(
        Long id,
        String codigoOrden,
        String pacienteNombre,
        String medicoNombre,
        OrdenLaboratorio.EstadoOrden estado,
        LocalDateTime fechaSolicitud,
        int totalExamenes,
        int completados
    ) {}

    public record ResultadoResumen(
        Long id,
        String loincCodigo,
        String nombreExamen,
        String valorResultado,
        String unidadMedida,
        String rangoReferencia,
        ResultadoLaboratorio.EstadoResultado estadoResultado,
        LocalDateTime fechaRegistro
    ) {}

    public record OrdenDetalle(
        Long id,
        String codigoOrden,
        String pacienteNombre,
        String medicoNombre,
        OrdenLaboratorio.EstadoOrden estado,
        String indicaciones,
        LocalDateTime fechaSolicitud,
        List<ResultadoResumen> resultados
    ) {}
}
