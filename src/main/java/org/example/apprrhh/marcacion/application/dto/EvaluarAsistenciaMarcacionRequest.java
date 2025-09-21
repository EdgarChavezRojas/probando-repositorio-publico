package org.example.apprrhh.marcacion.application.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

public record EvaluarAsistenciaMarcacionRequest(
    @NotNull Long idEmpleado,
    @NotNull LocalDate fecha,
    @NotNull LocalTime horaEsperada,
    @NotNull Long idRegla
) {}
