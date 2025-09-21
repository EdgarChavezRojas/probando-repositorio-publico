package org.example.apprrhh.saldoVacaciones.application.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record SaldoVacacionesRequest(@NotNull Long idEmpleado,
                                     @NotNull Long idPolitica,
                                     @NotNull Integer anio,
                                     @Min(0) Integer diasAsignados,
                                     @Min(0) Integer diasTomados) {
}
