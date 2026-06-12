package com.sighosp.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public class TelemedicinaDto {

    public record SalaEsperaResponse(
        Long citaId,
        String pacienteNombre,
        String medicoNombre,
        String especialidad,
        String avatarMedico,
        LocalDate fechaCita,
        LocalTime horaCita,
        String estado,
        String codigoSala
    ) {}

    public record IniciarConsultaRequest(
        Long citaId
    ) {}
}
