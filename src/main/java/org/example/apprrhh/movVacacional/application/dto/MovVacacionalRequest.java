package org.example.apprrhh.movVacacional.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record MovVacacionalRequest(@NotNull Long idEmpleado,
                                   Long idPolitica,
                                   @NotBlank String tipo,
                                   @Positive int dias,
                                   @NotNull LocalDate fecha,
                                   @NotBlank String origen,
                                   Long idOrigen) {
}
