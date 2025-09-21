package org.example.apprrhh.comprobanteContable.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ComprobanteContableRequest(@NotNull Long idNomina,
                                         @NotBlank String numero,
                                         @NotNull LocalDate fecha,
                                         @NotNull @PositiveOrZero BigDecimal totalDebito,
                                         @NotNull @PositiveOrZero BigDecimal totalCredito,
                                         @NotBlank String estado) {
}
