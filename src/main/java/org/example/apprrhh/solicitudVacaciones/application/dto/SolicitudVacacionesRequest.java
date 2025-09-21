package org.example.apprrhh.solicitudVacaciones.application.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record SolicitudVacacionesRequest(@NotNull Long idEmpleado,
                                         @NotNull @FutureOrPresent LocalDate desde,
                                         @NotNull @FutureOrPresent LocalDate hasta,
                                         @NotBlank String estado,
                                         Long aprobadoPor) {
}
