package org.example.apprrhh.boletaEgreso.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record BoletaEgresoRequest(Long idBoleta,
                                  Long idEgreso,
                                  @NotNull @Positive BigDecimal monto) {
}
