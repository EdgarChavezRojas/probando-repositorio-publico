package org.example.apprrhh.boletaIngreso.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record BoletaIngresoRequest(@NotNull Long idBoleta,
                                   @NotNull Long idIngreso,
                                   @Positive BigDecimal monto) {
}
