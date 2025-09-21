package org.example.apprrhh.calendarioLaboral.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CalendarioLaboralRequest(@NotBlank String nombre,
                                       @NotBlank String zonaHoraria,
                                       @NotNull LocalDate vigenteDesde,
                                       @NotNull LocalDate vigenteHasta) {
}
