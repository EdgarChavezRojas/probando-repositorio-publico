package org.example.apprrhh.jornadaDiaria.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDate;

public record JornadaDiariaRequest(@NotNull Long idEmpleado,
                                   @NotNull LocalDate fecha,
                                   @PositiveOrZero int minTrabajados,
                                   @PositiveOrZero int minTarde,
                                   @PositiveOrZero int minHextra,
                                   @NotNull String estado,
                                   String observacion,
                                   @NotNull Long idReglaAsistencia,
                                   @NotNull Long idReglaHoraExtra) {
}
