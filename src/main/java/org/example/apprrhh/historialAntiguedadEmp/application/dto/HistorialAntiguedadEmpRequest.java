package org.example.apprrhh.historialAntiguedadEmp.application.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record HistorialAntiguedadEmpRequest(@NotNull Long idEmpleado,
                                            @PositiveOrZero Integer aniosCalc,
                                            @DecimalMin(value = "0.0", inclusive = false) @DecimalMax("100.0") BigDecimal porcentajeAplicado,
                                            @NotBlank @Size(max = 20) String periodo) {
}
