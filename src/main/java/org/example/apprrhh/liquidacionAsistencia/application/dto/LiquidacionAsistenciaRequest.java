package org.example.apprrhh.liquidacionAsistencia.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record LiquidacionAsistenciaRequest(@NotNull Long idNomina,
                                           @NotBlank String periodo,
                                           @NotNull LocalDate fechaProceso,
                                           @NotNull String estado) {
}
