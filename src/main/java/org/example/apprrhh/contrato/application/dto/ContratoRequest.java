package org.example.apprrhh.contrato.application.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ContratoRequest(@NotNull Long idEmpleado,
                              @NotNull Long idTipoContrato,
                              @NotNull LocalDate fechaInicio,
                              LocalDate fechaFin,
                              @NotNull @Positive BigDecimal salario,
                              String pdfContrato) { // Campo opcional para adjuntar PDF
}
