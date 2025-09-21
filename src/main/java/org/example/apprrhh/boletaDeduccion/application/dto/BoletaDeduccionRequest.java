package org.example.apprrhh.boletaDeduccion.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record BoletaDeduccionRequest(@NotNull Long idBoleta,
                                     @NotNull Long idDeduccion,
                                     @PositiveOrZero Double monto) {
}
