package org.example.apprrhh.nomina.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record NominaRequest(@NotNull Long idGrupo,
                            @NotNull Long idTipoPago,
                            @NotBlank @Pattern(regexp = "^[0-9]{4}-(0[1-9]|1[0-2])$", message = "Periodo debe ser YYYY-MM") String periodo,
                            @NotNull LocalDate fechaProceso,
                            Long idFlujoAprobacion,
                            Long idPlantillaPlanilla) {
}
